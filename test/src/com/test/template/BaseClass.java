package com.test.template;

public class BaseClass {
	
    // The template method defines the algorithm's skeleton
    public final void process() {
    	
		start();
        step1();
        step2();
        finalStep();
    }

    // Methods to be implemented by subclasses
    protected void start() {
		System.out.println("Start from BaseClass.");
	}
    protected void step1() {
		System.out.println("step1 from BaseClass.");
	}
    protected void step2() {
		System.out.println("step2 from BaseClass.");
	}
	protected void finalStep() {
		System.out.println("Final from BaseClass.");
	}
}
