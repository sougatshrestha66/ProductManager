

public class Main {
    public static void main(String[] args) {
        ProductStorage ps = new JdbcProductStorage();
        ProductMenu pm = new ProductMenu(ps);
        pm.runMenu();
    }
}