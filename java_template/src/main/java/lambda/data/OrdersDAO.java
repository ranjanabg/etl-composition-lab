package lambda.data;

/**
 * @author Ranjana Bongale Ganesh
 */
public interface OrdersDAO {

    public boolean createOrder(final OrderDTO orderDto);

    public boolean deleteAll();

}
