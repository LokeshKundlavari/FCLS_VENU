//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : FilterPredicateBuilder                      //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : G Kishore Kumar                             //
//     Written on                       : 18Dec2023                                   //
//     Code Review by                   : Charm Bautista                              //
//     Code Review on                   : (Review on date)                            //
//     Description                      : Filter Predicate Builder 					  //
//                                                                                    //
//************************************************************************************//


package com.finexcore.fcls.usc.utils;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import com.finexcore.fcls.usc.data.entity.FilterCondition;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class FilterPredicateBuilder<T> {

	private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS");

	public List<T> filterEntities(List<T> dtos, List<FilterCondition> filterConditions) {
		Predicate<T> predicate = buildPredicate(filterConditions);
		return dtos.stream().filter(predicate).collect(Collectors.toList());
	}

	private Predicate<T> buildPredicate(List<FilterCondition> filterConditions) {
		Predicate<T> predicate = p -> true;
		Predicate<T> combinedPredicate = null;

		for (FilterCondition condition : filterConditions) {
			String fieldName = condition.getFieldCode();
			String operator = condition.getOperator();
			Object value = condition.getValue();
			Predicate<T> conditionPredicate = buildConditionPredicate(fieldName, operator, value);
			if (conditionPredicate != null) {
				if (combinedPredicate == null) {
					combinedPredicate = conditionPredicate;
				} else {
					if ("OR".equalsIgnoreCase(condition.getJoin())) {
						combinedPredicate = combinedPredicate.or(conditionPredicate);
					} else {
						combinedPredicate = combinedPredicate.and(conditionPredicate);
					}
				}
			}
		}
		if (combinedPredicate != null) {
			predicate = predicate.and(combinedPredicate);
		}
		return predicate;
	}

	private Predicate<T> buildConditionPredicate(String fieldName, String operator, Object value) {
		return dto -> {
			try {
				Class<?> clazz = dto.getClass();
				Field field = clazz.getDeclaredField(fieldName);
				field.setAccessible(true);
				Object fieldValue = field.get(dto);
				return applyOperator(fieldValue, operator, value);
			} catch (NoSuchFieldException | IllegalAccessException e) {
				e.printStackTrace();
				return false;
			}
		};
	}

	private boolean applyOperator(Object fieldValue, String operator, Object value) {
		switch (operator) {
		case "EQ":
			return fieldValue != null && (fieldValue.toString()).equals(value);
		case "NOTEQ":
			return fieldValue == null || !((fieldValue.toString()).equals(value));
		case "GT":
			return fieldValue != null && compareValues(fieldValue, value, "GT");
		case "GTE":
			return fieldValue != null && compareValues(fieldValue, value, "GTE");
		case "LT":
			return fieldValue != null && compareValues(fieldValue, value, "LT");
		case "LTE":
			return fieldValue != null && compareValues(fieldValue, value, "LTE");
		case "IN":
			if (value instanceof String) {
				String[] valuesArray = ((String) value).split(",");
				return Arrays.asList(valuesArray).contains(fieldValue.toString());
			}
			return false;
		case "NOTIN":
			if (value instanceof String) {
				String[] valuesArray = ((String) value).split(",");
				return !Arrays.asList(valuesArray).contains(fieldValue.toString());
			}
			return true;
		case "NOTGT":
			return fieldValue != null && compareValues(fieldValue, value, "NOTGT");
		case "NOTGTE":
			return fieldValue != null && compareValues(fieldValue, value, "NOTGTE");
		case "NOTLT":
			return fieldValue != null && compareValues(fieldValue, value, "NOTLT");
		case "NOTLTE":
			return fieldValue != null && compareValues(fieldValue, value, "NOTLTE");
		case "CONTS":
			return fieldValue != null && fieldValue.toString().contains(value.toString());
		case "NOTCT":
			return fieldValue == null || !fieldValue.toString().contains(value.toString());
		case "STARTSW":
			return fieldValue != null && fieldValue.toString().startsWith(value.toString());
		case "NSTARTSW":
			return fieldValue == null || !fieldValue.toString().startsWith(value.toString());
		case "ENDSW":
			return fieldValue != null && fieldValue.toString().endsWith(value.toString());
		case "NENDSW":
			return fieldValue == null || !fieldValue.toString().endsWith(value.toString());
		case "ISNULL":
			return fieldValue == null;
		case "ISNOTNULL":
			return fieldValue != null;
		default:
			return false;

		case "BW":
			if (value instanceof String && fieldValue != null) {
				if (fieldValue instanceof LocalDateTime || fieldValue instanceof Timestamp
						|| fieldValue instanceof Date) {
					String[] dateValues = ((String) value).split(",");
					if (dateValues.length == 2) {
						LocalDateTime startDate = LocalDateTime.parse(dateValues[0], formatter);
						LocalDateTime endDate = LocalDateTime.parse(dateValues[1], formatter);
						LocalDateTime fieldValueDateTime = null;
						if (fieldValue instanceof LocalDateTime) {
							fieldValueDateTime = (LocalDateTime) fieldValue;
						} else if (fieldValue instanceof Timestamp) {
							fieldValueDateTime = ((Timestamp) fieldValue).toLocalDateTime();
						} else if (fieldValue instanceof Date) {
							fieldValueDateTime = ((Date) fieldValue).toInstant().atZone(ZoneId.systemDefault())
									.toLocalDateTime();
						}
						if (fieldValueDateTime != null) {
							return fieldValueDateTime.isAfter(startDate) && fieldValueDateTime.isBefore(endDate);
						}
					}
				} else {
					String[] numberValues = ((String) value).split(",");
					if (numberValues.length == 2) {
						BigDecimal startValue = new BigDecimal(numberValues[0]);
						BigDecimal endValue = new BigDecimal(numberValues[1]);
						BigDecimal fieldValueNumber = new BigDecimal(fieldValue.toString().replace(",", ""));
						return fieldValueNumber.compareTo(startValue) >= 0 && fieldValueNumber.compareTo(endValue) <= 0;
					}
				}

			}
			return false;
		case "NOTBW":
			if (value instanceof String && fieldValue != null) {
				if (fieldValue instanceof LocalDateTime || fieldValue instanceof Timestamp
						|| fieldValue instanceof Date) {
					String[] dateValues = ((String) value).split(",");
					if (dateValues.length == 2) {
						LocalDateTime startDate = LocalDateTime.parse(dateValues[0], formatter);
						LocalDateTime endDate = LocalDateTime.parse(dateValues[1], formatter);
						LocalDateTime fieldValueDateTime = null;
						if (fieldValue instanceof LocalDateTime) {
							fieldValueDateTime = (LocalDateTime) fieldValue;
						} else if (fieldValue instanceof Timestamp) {
							fieldValueDateTime = ((Timestamp) fieldValue).toLocalDateTime();
						} else if (fieldValue instanceof Date) {
							fieldValueDateTime = ((Date) fieldValue).toInstant().atZone(ZoneId.systemDefault())
									.toLocalDateTime();
						}
						if (fieldValueDateTime != null) {
							return !fieldValueDateTime.isAfter(startDate) || !fieldValueDateTime.isBefore(endDate);
						}

					}
				} else {
					String[] numberValues = ((String) value).split(",");
					if (numberValues.length == 2) {
						BigDecimal startValue = new BigDecimal(numberValues[0]);
						BigDecimal endValue = new BigDecimal(numberValues[1]);
						BigDecimal fieldValueNumber = new BigDecimal(fieldValue.toString().replace(",", ""));
						return fieldValueNumber.compareTo(startValue) < 0 || fieldValueNumber.compareTo(endValue) > 0;
					}
				}
			}
			return false;
		case "AF":
			if (value instanceof String) {
				LocalDateTime dateValue = LocalDateTime.parse((String) value, formatter);
				LocalDateTime fieldValueDateTime = null;
				if (fieldValue instanceof LocalDateTime) {
					fieldValueDateTime = (LocalDateTime) fieldValue;
				} else if (fieldValue instanceof Timestamp) {
					fieldValueDateTime = ((Timestamp) fieldValue).toLocalDateTime();
				} else if (fieldValue instanceof Date) {
					fieldValueDateTime = ((Date) fieldValue).toInstant().atZone(ZoneId.systemDefault())
							.toLocalDateTime();
				}
				if (fieldValueDateTime != null) {
					return fieldValueDateTime.isAfter(dateValue);
				}

			}
			return false;
		case "BF":
			if (value instanceof String) {
				LocalDateTime dateValue = LocalDateTime.parse((String) value, formatter);
				LocalDateTime fieldValueDateTime = null;
				if (fieldValue instanceof LocalDateTime) {
					fieldValueDateTime = (LocalDateTime) fieldValue;
				} else if (fieldValue instanceof Timestamp) {
					fieldValueDateTime = ((Timestamp) fieldValue).toLocalDateTime();
				} else if (fieldValue instanceof Date) {
					fieldValueDateTime = ((Date) fieldValue).toInstant().atZone(ZoneId.systemDefault())
							.toLocalDateTime();
				}
				if (fieldValueDateTime != null) {
					return fieldValueDateTime.isBefore(dateValue);
				}

			}
			return false;
		}
	}

	private boolean compareValues(Object fieldValue, Object value, String operator) {
		try {
			BigDecimal fieldValueNumber = new BigDecimal(fieldValue.toString());
			BigDecimal parsedValue = new BigDecimal(value.toString());

			int comparisonResult = fieldValueNumber.compareTo(parsedValue);
			switch (operator) {
			case "GT":
				return comparisonResult > 0;
			case "LT":
				return comparisonResult < 0;
			case "GTE":
				return comparisonResult >= 0;
			case "LTE":
				return comparisonResult <= 0;
			case "NOTGT":
				return comparisonResult <= 0;
			case "NOTLT":
				return comparisonResult >= 0;
			case "NOTGTE":
				return comparisonResult < 0;
			case "NOTLTE":
				return comparisonResult > 0;
			default:
				return false;
			}
		} catch (NumberFormatException e) {
			log.error(e.getMessage());
			return false;
		}
	}
}
