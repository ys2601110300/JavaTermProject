package cafe.domain;

public class CafeOrder {
    private long orderId;
    private long userId;
    private String userName;
    private String orderDatetime;
    private String orderStatus;
    private String totalAmount;
    public long getOrderId() { return orderId; }
    public void setOrderId(long orderId) { this.orderId = orderId; }
    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getOrderDatetime() { return orderDatetime; }
    public void setOrderDatetime(String orderDatetime) { this.orderDatetime = orderDatetime; }
    public String getOrderStatus() { return orderStatus; }
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }
    public String getTotalAmount() { return totalAmount; }
    public void setTotalAmount(String totalAmount) { this.totalAmount = totalAmount; }
}
