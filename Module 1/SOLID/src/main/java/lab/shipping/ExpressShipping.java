package lab.shipping;

import java.math.BigDecimal;

public final class ExpressShipping implements ShippingRule {
    private static final BigDecimal SHIPPING_COST = new BigDecimal("120.00");

    @Override
    public BigDecimal costFor(BigDecimal orderSubtotal) {
        return SHIPPING_COST;
    }
}
