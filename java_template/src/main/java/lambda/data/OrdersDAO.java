package lambda.data;
import java.sql.PreparedStatement;
import java.sql.Connection;

/**
 * @author Ranjana Bongale Ganesh
 */
public interface OrdersDAO {
<<<<<<< HEAD
	public boolean createOrder(final OrderDTO orderDto);
        public PreparedStatement createOrderNew();
        public void addBatchFunction(final OrderDTO orderDto);
        public void executeUpdateFunction();
            public boolean deleteAll();
	
=======

    public boolean createOrder(final OrderDTO orderDto);

    public boolean deleteAll();

>>>>>>> f70cbeb9851d1f921be749d6b400abc33ecf2469
}
