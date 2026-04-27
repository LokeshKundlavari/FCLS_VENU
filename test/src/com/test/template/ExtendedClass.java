package com.test.template;

public class ExtendedClass extends BaseClass {

    @Override
    protected void start() {
        System.out.println("Start step from ExtendedClass.");
    }
	
	@Override
    protected void finalStep() {
        System.out.println("Final step from ExtendedClass.");
    }

}

