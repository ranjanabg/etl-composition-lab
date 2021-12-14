package lambda.data;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import static lambda.data.OrderDTO.DATE_FORMAT;
/**
 * @author Ranjana Bongale Ganesh
 */
public class OrdersDAOAuroraImpl implements OrdersDAO {

	public static final String MYSQL_INSTANCE_IP = "tcss562-project.cluster-cblp7mbc0hei.us-east-2.rds.amazonaws.com";
	public static final String MYSQL_USERNAME = "admin";
	public static final String MYSQL_PASSWORD = "Pranik2020";
	public static final String MYSQL_DB_NAME = "tcss562";
	public static final String MYSQL_TABLE_NAME = "ORDERS";
	public static final String MYSQL_CONNECTOR = "jdbc:mysql://" + MYSQL_INSTANCE_IP
									+ ":3306/" + MYSQL_DB_NAME
									+ "?user=" + MYSQL_USERNAME
									+ "&password=" + MYSQL_PASSWORD;

	public OrdersDAOAuroraImpl() {
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
		} catch (final ClassNotFoundException ex) {
			ex.printStackTrace();
		}
	}

	/**
	 * Creates an order record in the Aurora database table based on the given order information
	 * @return
	 */
	public boolean createOrder(final OrderDTO orderDto) {
		return executeSqlStatement(String.format(
				"INSERT IGNORE INTO %S VALUES ("
				+ "'%s', \"%s\", '%s', '%s',"
				+ "'%s', STR_TO_DATE('%s', '%s'), '%s', STR_TO_DATE('%s', '%s'),"
				+ "'%s', '%s', '%s', '%s',"
				+ "'%s', '%s', '%s', '%s');",
				MYSQL_TABLE_NAME,
				orderDto.getRegion(),
				orderDto.getCountry(),
				orderDto.getItemType(),
	    		orderDto.getSalesChannel(),
	    		orderDto.getOrderPriority(),
	    		DATE_FORMAT.format(orderDto.getOrderDate()), "%m/%d/%Y",
	    		orderDto.getOrderId(),
	    		DATE_FORMAT.format(orderDto.getShipDate()), "%m/%d/%Y",
	    		orderDto.getUnitsSold(),
	    		orderDto.getUnitCost(),
	    		orderDto.getUnitCost(),
	    		orderDto.getTotalRevenue(),
	    		orderDto.getTotalCost(),
	    		orderDto.getTotalProfit(),
	    		orderDto.getOrderProcessingTime(),
	    		orderDto.getGrossMargin()));
	}

    /**
     * Deletes all the records in the database table
     * @return
     */
    public boolean deleteAll() {
            return executeSqlStatement("DELETE FROM " + MYSQL_TABLE_NAME);
    }
    
	/**
	 * Executes the given SQL statement
	 * @param sql
	 * @return
	 */
	private boolean executeSqlStatement(final String sql) {
        try (final Connection connection = DriverManager
        		.getConnection(MYSQL_CONNECTOR)) {
    		final Statement sqlStatement = connection.createStatement();
    		sqlStatement.executeUpdate(sql);

    		return true;
        } catch (final SQLException ex) {
        	ex.printStackTrace();
            return false;
        }
	}

}
