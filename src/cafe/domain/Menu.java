package cafe.domain;

public class Menu {
    private long menuId;
    private long categoryId;
    private String categoryName;
    private String menuName;
    private long price;
    private String saleStatus;
    public long getMenuId() { return menuId; }
    public void setMenuId(long menuId) { this.menuId = menuId; }
    public long getCategoryId() { return categoryId; }
    public void setCategoryId(long categoryId) { this.categoryId = categoryId; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public String getMenuName() { return menuName; }
    public void setMenuName(String menuName) { this.menuName = menuName; }
    public long getPrice() { return price; }
    public void setPrice(long price) { this.price = price; }
    public String getSaleStatus() { return saleStatus; }
    public void setSaleStatus(String saleStatus) { this.saleStatus = saleStatus; }
    @Override public String toString() { return menuId + " | " + menuName + " (" + price + "원)"; }
}
