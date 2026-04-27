/**
 * 
 */
package com.finexcore.fcls.usc.data;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.text.DecimalFormat;

import org.apache.commons.lang3.StringUtils;
import org.springframework.util.Assert;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Embeddable;
import lombok.NoArgsConstructor;

/**
 * 
 */
@NoArgsConstructor
@Embeddable
public class Money {
	private BigDecimal amount;
	private String currency;

	public static final int DEFAULT_CURRENCY_SCALE = 2;
	public static final int JPY_CURRENCY_SCALE = 3;
	public static final RoundingMode CURRENCY_ROUNDING_MODE = RoundingMode.HALF_UP;
	public static final MathContext OPERATION_MATH_CONTEXT = MathContext.DECIMAL128;
	public static final String DEFAULT_CCY = "USD";
	
	public Money(String value) {
        this(new BigDecimal(value.replaceAll("[A-Z,a-z ]", "")),value.replaceAll("[0-9., ]", ""));
    }

    public Money(BigDecimal amount, String currency) {
        this(currency, amount, "JPY".equalsIgnoreCase(currency) ? JPY_CURRENCY_SCALE : DEFAULT_CURRENCY_SCALE);
    }

    public Money(String currency, BigDecimal amount, int scale) {
        Assert.notNull(amount, "amount is required");
        amount = amount.setScale(scale, CURRENCY_ROUNDING_MODE);
        if (StringUtils.isEmpty(currency)) {
            this.currency = DEFAULT_CCY;
        } else {
            this.currency = currency.trim().toUpperCase();
        }
        this.amount = amount;
    }

    public Money(String currency, Double amount) {
        this(BigDecimal.valueOf(amount),currency);
    }

    public Money(Double amount) {
        this(BigDecimal.valueOf(amount),null);
    }

    public Money(int amount) {
        this(BigDecimal.valueOf(amount),null);
    }

    public Money(Long amount) {
        this(BigDecimal.valueOf(amount), null);
    }
	
	/**
	 * @return the amount
	 */
	public BigDecimal getAmount() {
		return amount;
	}

	/**
	 * @return the currency
	 */
	public String getCurrency() {
		return currency;
	}

	private String formatAmount() {
        DecimalFormat df = new DecimalFormat();
        df.setMinimumFractionDigits(this.getScale());
        return df.format(this.amount);
    }

	@Override
	public String toString() {
		return formatAmount() + " " + this.currency;
	}
	
	/**
	 * Compares 2 money instances
	 * @param m another money to compare to this instance
	 * @return -2 or (negative) if the currency or 
	 */
	public int compareTo(Money m) {
        if (!this.currency.equalsIgnoreCase(m.currency)) {
            return -2;
        }
        return this.amount.compareTo(m.amount);
    }
	
	/**
     * checks if money amount is less than or equals 0
     *
     * @return true if this money has amount that is zero
     */
	@JsonIgnore
    public boolean isZeroOrLess() {
        if (this.amount.compareTo(BigDecimal.ZERO) < 1) {
            return true;
        }
        return false;
    }
	
	@JsonIgnore
	public boolean isJpy() {
		return "JPY".equalsIgnoreCase(currency);
	}
	
	@JsonIgnore
	public int getScale() {
		return this.isJpy() ? JPY_CURRENCY_SCALE : DEFAULT_CURRENCY_SCALE;
	}
	
	/**
     * Add 2 money objects and returns the result. Both money currencies must be equal; 
     * E.g Money instances of USD and AED cannot be added.
     *
     * @param m another money instance
     * @return a new Money object of the result of the addition
     * @throws IllegalArgumentException if both currencies are not equal
     */
    public Money add(Money m) {
        Assert.isTrue(this.currency.equalsIgnoreCase(m.currency),
                "cannot add money of different currencies. Convert first");
        return new Money(this.currency, this.amount.add(m.amount, OPERATION_MATH_CONTEXT), this.getScale());
    }
    
    /**
     * Add this amount to this money instance. The currency remains the same
     *
     * @param amount the amount to add
     * @return
     * @throws IllegalArgumentException if amount is null
     */
    public Money add(BigDecimal amount) {
        Assert.notNull(amount, "Amount required for add");
        return new Money(this.currency, this.amount.add(amount, OPERATION_MATH_CONTEXT), this.getScale());
    }

    /**
     * Add this amount to this money instance. The currency remains the same
     *
     * @param amount the amount to add
     * @return
     * @throws IllegalArgumentException if amount is null
     */
    public Money add(double amount) {
        Assert.notNull(amount, "Amount required for add");
        return new Money(this.currency, this.amount.add(BigDecimal.valueOf(amount), OPERATION_MATH_CONTEXT), this.getScale());
    }
    
    /**
     * Subtract the subtrahend from this money object and return the result. Both money currencies must be equal; 
     * E.g Money instances of USD and AED cannot be added.
     *
     * @param subtrahend the money (amount) recipients be subtracted 
     * @return a new Money of the result 
     * @throws IllegalArgumentException if both currencies are not equal
     */
    public Money subtract(Money subtrahend) {
        Assert.isTrue(this.currency.equalsIgnoreCase(subtrahend.currency),
                "cannot add money of different currencies. Convert first");
        return new Money(this.currency, this.amount.subtract(subtrahend.amount, OPERATION_MATH_CONTEXT), this.getScale());
    }
    
    /**
     * Subtract the amount from this money the specified
     *
     * @param amount
     * @return A new Money object of the difference
     * @throws IllegalArgumentException if amount is null
     */
    public Money subtract(BigDecimal amount) {
        Assert.notNull(amount, "Amount required for subtract");
        return new Money(this.currency, this.amount.subtract(amount, OPERATION_MATH_CONTEXT), this.getScale());
    }

    /**
     * Subtract the amount from this money the specified
     *
     * @param amount
     * @return A new Money object of the difference
     * @throws IllegalArgumentException if amount is null
     */
    public Money subtract(double amount) {
        Assert.notNull(amount, "Amount required for add");
        return new Money(this.currency, this.amount.subtract(BigDecimal.valueOf(amount), OPERATION_MATH_CONTEXT),
                this.getScale());
    }
    
    /**
     * Multiply this Money with m
     *
     * @param m the money whose amount is the multiplicand
     * @return the resulting money with same scale as this Money
     * @throws IllegalArgumentException if both currencies are not the same
     */
    public Money multiply(Money m) {
        Assert.isTrue(this.currency.equalsIgnoreCase(m.currency),
                "cannot multiply money of different currencies.Convert first");
        return new Money(this.currency, this.amount.multiply(m.amount, OPERATION_MATH_CONTEXT), this.getScale());
    }

    /**
     * multiply this money with an amount
     *
     * @param amount
     * @return
     * @throws IllegalArgumentException if amount is null
     */
    public Money multiply(BigDecimal amount) {
        Assert.notNull(amount, "Amount required for multiply");
        return new Money(this.currency, this.amount.multiply(amount, OPERATION_MATH_CONTEXT), this.getScale());
    }

    /**
     * multiply this money with amount
     *
     * @param amount
     * @return
     * @throws IllegalArgumentException if amount is null
     */
    public Money multiply(double amount) {
        Assert.notNull(amount, "Amount required for multiply");
        return new Money(this.currency, this.amount.multiply(BigDecimal.valueOf(amount), OPERATION_MATH_CONTEXT),
                this.getScale());
    }
    
    /**
     * divide this Money by divisor
     *
     * @param m the money whose amount is the dividend
     * @return the resulting money with same scale as this Money
     * @throws IllegalArgumentException if both currencies are not the same
     */
    public Money divide(Money divisor) {
        Assert.isTrue(this.currency.equalsIgnoreCase(divisor.currency),
                "cannot divide money of different currencies.Convert first");
        return new Money(this.currency, this.amount.divide(divisor.amount, OPERATION_MATH_CONTEXT), this.getScale());
    }

    /**
     * divide this money with amount
     *
     * @param amount
     * @return the resulting money with same scale as this Money
     * @throws IllegalArgumentException if amount is null
     */
    public Money divide(BigDecimal amount) {
        Assert.notNull(amount, "Amount required for divide");
        return new Money(this.currency, this.amount.divide(amount, OPERATION_MATH_CONTEXT), this.getScale());
    }

    /**
     * divide this money with amount
     *
     * @param amount
     * @return the resulting money with same scale as this Money
     * @throws IllegalArgumentException if amount is null
     */
    public Money divide(double amount) {
        Assert.notNull(amount, "Amount required for divide");
        return new Money(this.currency, this.amount.divide(BigDecimal.valueOf(amount), OPERATION_MATH_CONTEXT),
                this.getScale());
    }
	
	@Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        Money other = (Money) obj;
        if (amount == null) {
            if (other.amount != null)
                return false;
        } else if (!amount.equals(other.amount))
            return false;
        if (currency == null) {
            if (other.currency != null)
                return false;
        } else if (!currency.equals(other.currency))
            return false;
        if (this.getScale() != other.getScale())
            return false;
        return true;
    }
    
}
