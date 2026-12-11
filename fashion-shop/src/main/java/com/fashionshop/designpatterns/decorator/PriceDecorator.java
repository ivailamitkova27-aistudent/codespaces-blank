package com.fashionshop.designpatterns.decorator;

/** Абстрактен декоратор: обгръща друг {@link PriceComponent} и делегира към него. */
public abstract class PriceDecorator implements PriceComponent {

    protected final PriceComponent wrapped;

    protected PriceDecorator(PriceComponent wrapped) { this.wrapped = wrapped; }
}
