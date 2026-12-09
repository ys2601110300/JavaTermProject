package cafe.domain;

public class OrderItem {
    private long menuId;
    private String menuName;
    private long quantity;
    private long unitPrice;
    public long getMenuId() { return menuId; }
    public void setMenuId(long menuId) { this.menuId = menuId; }
    public String getMenuName() { return menuName; }
    public void setMenuName(String menuName) { this.menuName = menuName; }
    public long getQuantity() { return quantity; }
    public void setQuantity(long quantity) { this.quantity = quantity; }
    public long getUnitPrice() { return unitPrice; }
    public void setUnitPrice(long unitPrice) { this.unitPrice = unitPrice; }
}
