//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : FilterEvaluator                             //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : G Kishore Kumar                             //
//     Written on                       : 18Dec2023                                   //
//     Code Review by                   : Charm Bautista                              //
//     Code Review on                   : (Review on date)                            //
//     Description                      : Filter Evaluator 							  //
//                                                                                    //
//************************************************************************************//


package com.finexcore.fcls.usc.utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import org.springframework.data.jpa.domain.Specification;

import com.finexcore.fcls.usc.data.entity.FilterCondition;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

public class FilterEvaluator<T> {

	private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS");

	private final List<FilterCondition> filterConditions;

	public FilterEvaluator(List<FilterCondition> filterConditions) {
		this.filterConditions = filterConditions;
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	public Specification<T> buildSpecification() {
		return (Root<T> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) -> {
			Predicate finalPredicate = null;

			Collections.sort(filterConditions, Comparator.comparingInt(each -> Integer.parseInt(each.getSequence())));

			for (FilterCondition filterCondition : filterConditions) {
				String fieldName = filterCondition.getFieldCode();
				String operator = filterCondition.getOperator();
				Object value = filterCondition.getValue();

				if (fieldName != null && operator != null) {
					Predicate condition = null;

					switch (operator) {
					case "EQ":
						condition = criteriaBuilder.equal(root.get(fieldName), value);
						break;
					case "NOTEQ":
						condition = criteriaBuilder.notEqual(root.get(fieldName), value);
						break;
					case "GT":
						condition = criteriaBuilder.greaterThan(root.get(fieldName), (Comparable) value);
						break;
					case "GTE":
						condition = criteriaBuilder.greaterThanOrEqualTo(root.get(fieldName), (Comparable) value);
						break;
					case "LT":
						condition = criteriaBuilder.lessThan(root.get(fieldName), (Comparable) value);
						break;
					case "LTE":
						condition = criteriaBuilder.lessThanOrEqualTo(root.get(fieldName), (Comparable) value);
						break;

					case "NOTGT":
						condition = criteriaBuilder.lessThanOrEqualTo(root.get(fieldName), (Comparable) value);
						break;
					case "NOTGTE":
						condition = criteriaBuilder.lessThan(root.get(fieldName), (Comparable) value);
						break;
					case "NOTLT":
						condition = criteriaBuilder.greaterThanOrEqualTo(root.get(fieldName), (Comparable) value);
						break;
					case "NOTLTE":
						condition = criteriaBuilder.greaterThan(root.get(fieldName), (Comparable) value);
						break;
					case "CONTS":
						condition = criteriaBuilder.like(root.get(fieldName), "%" + value + "%");
						break;
					case "NOTCT":
						condition = criteriaBuilder.notLike(root.get(fieldName), "%" + value + "%");
						break;
					case "STARTSW":
						condition = criteriaBuilder.like(root.get(fieldName), value + "%");
						break;
					case "ENDSW":
						condition = criteriaBuilder.like(root.get(fieldName), "%" + value);
						break;
					case "NSTARTSW":
						condition = criteriaBuilder.notLike(root.get(fieldName), value + "%");
						break;
					case "NENDSW":
						condition = criteriaBuilder.notLike(root.get(fieldName), "%" + value);
						break;
					case "IN":
						if (value instanceof String) {
							List<String> inValues = Arrays.asList(((String) value).split(","));
							condition = root.get(fieldName).in(inValues);
						}
						break;
					case "NOTIN":
						if (value instanceof String) {
							List<String> notInValues = Arrays.asList(((String) value).split(","));
							condition = criteriaBuilder.not(root.get(fieldName).in(notInValues));
						}
						break;
					case "ISNULL":
						condition = criteriaBuilder.isNull(root.get(fieldName));
						break;
					case "ISNOTNULL":
						condition = criteriaBuilder.isNotNull(root.get(fieldName));
						break;
					case "BW":

						if (value instanceof String) {
							if (((String) value).contains(":") || ((String) value).contains("-")) {
								Map<String, LocalDateTime> dates = this.extractDates(value);
								dates.get("lb");
								dates.get("ub");
								condition = criteriaBuilder.between(root.get(fieldName), dates.get("lb"),
										dates.get("ub"));
							} else {
								String[] split = ((String) value).split(",");
								condition = criteriaBuilder.between(root.get(fieldName), split[0], split[1]);
							}

						}
						break;
					case "NOTBW":

						if (value instanceof String) {
							if (((String) value).contains(":") || ((String) value).contains("-")) {
								Map<String, LocalDateTime> dates = this.extractDates(value);
								dates.get("lb");
								dates.get("ub");
								condition = criteriaBuilder.not(
										criteriaBuilder.between(root.get(fieldName), dates.get("lb"), dates.get("ub")));
							} else {
								String[] split = ((String) value).split(",");
								condition = criteriaBuilder
										.not(criteriaBuilder.between(root.get(fieldName), split[0], split[1]));
							}

						}

						break;

					case "BF":
						if (value instanceof String) {
							LocalDateTime dateTime = LocalDateTime.parse((String) value, formatter);
							condition = criteriaBuilder.lessThan(root.get(fieldName), dateTime);
						}
						break;
					case "AF":
						if (value instanceof String) {
							LocalDateTime dateTime = LocalDateTime.parse((String) value, formatter);
							condition = criteriaBuilder.greaterThan(root.get(fieldName), dateTime);
						}
						break;
					}
					if (finalPredicate == null) {
						finalPredicate = condition;
					} else {
						if ("OR".equalsIgnoreCase(filterCondition.getJoin())) {
							finalPredicate = criteriaBuilder.or(finalPredicate, condition);
						} else {
							finalPredicate = criteriaBuilder.and(finalPredicate, condition);
						}
					}
				}
			}

			return finalPredicate;
		};

	}

	private Map<String, LocalDateTime> extractDates(Object value) {
		LocalDateTime lb = null;
		LocalDateTime ub = null;
		String[] split = ((String) value).split(",");
		if (split.length == 2) {
			LocalDateTime dt1 = LocalDateTime.parse(split[0], formatter);
			LocalDateTime dt2 = LocalDateTime.parse(split[1], formatter);
			lb = dt1.isBefore(dt2) ? dt1 : dt2;
			ub = dt1.isAfter(dt2) ? dt1 : dt2;
		}
		return Map.of("lb", lb, "ub", ub);
	}

}
