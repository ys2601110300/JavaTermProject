package cafe.controller;

import cafe.domain.*;
import cafe.repository.*;
import cafe.view.*;
import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;

public class CafeController extends JFrame {
    private UserRepository users=new UserRepository();
    private CategoryRepository categories=new CategoryRepository();
    private MenuRepository menus=new MenuRepository();
    private OrderRepository orders=new OrderRepository();
    public UserPanel userPanel=new UserPanel();
    public CategoryPanel categoryPanel=new CategoryPanel();
    public MenuPanel menuPanel=new MenuPanel();
    public OrderPanel orderPanel=new OrderPanel();
    public OrderHistoryPanel historyPanel=new OrderHistoryPanel();
    public SalesPanel salesPanel=new SalesPanel();
    public JTabbedPane tabs=new JTabbedPane();
    private JLabel status=new JLabel(" ");

    public CafeController() {
        setTitle("카페 주문 관리 시스템 | JavaTermProject");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        JLabel title=new JLabel("  카페 주문 관리 시스템");
        title.setFont(title.getFont().deriveFont(Font.BOLD,23f));
        title.setOpaque(true);title.setBackground(new Color(31,56,79));title.setForeground(Color.WHITE);
        title.setPreferredSize(new Dimension(1000,62));add(title,BorderLayout.NORTH);
        tabs.addTab("회원 관리",userPanel);tabs.addTab("분류 관리",categoryPanel);tabs.addTab("메뉴 관리",menuPanel);
        tabs.addTab("주문 등록",orderPanel);tabs.addTab("주문 내역 / 처리",historyPanel);tabs.addTab("판매 통계",salesPanel);
        add(tabs,BorderLayout.CENTER);
        status.setBorder(BorderFactory.createEmptyBorder(7,12,7,12));add(status,BorderLayout.SOUTH);
        JMenuBar bar=new JMenuBar();JMenu dbMenu=new JMenu("데이터베이스");JMenuItem refresh=new JMenuItem("전체 새로고침");
        refresh.addActionListener(e -> refreshAll());dbMenu.add(refresh);
        JMenuItem reconnect=new JMenuItem("접속 설정 변경");reconnect.addActionListener(e -> {if(ConnectionDialog.connect(this))refreshAll();});dbMenu.add(reconnect);
        bar.add(dbMenu);setJMenuBar(bar);
        connectButtons();
        setSize(1100,790);setMinimumSize(new Dimension(980,730));setLocationRelativeTo(null);
        refreshAll();setVisible(true);
    }

    private void connectButtons() {
        userPanel.btnSearch.addActionListener(e -> searchUsers());userPanel.search.addActionListener(e -> searchUsers());
        userPanel.btnInsert.addActionListener(e -> insertUser());userPanel.btnUpdate.addActionListener(e -> updateUser());userPanel.btnDelete.addActionListener(e -> deleteUser());
        categoryPanel.btnSearch.addActionListener(e -> searchCategories());categoryPanel.search.addActionListener(e -> searchCategories());
        categoryPanel.btnInsert.addActionListener(e -> insertCategory());categoryPanel.btnUpdate.addActionListener(e -> updateCategory());categoryPanel.btnDelete.addActionListener(e -> deleteCategory());
        menuPanel.btnSearch.addActionListener(e -> searchMenus());menuPanel.search.addActionListener(e -> searchMenus());
        menuPanel.btnInsert.addActionListener(e -> insertMenu());menuPanel.btnUpdate.addActionListener(e -> updateMenu());menuPanel.btnDelete.addActionListener(e -> deleteMenu());
        orderPanel.btnRefresh.addActionListener(e -> refreshOptions());orderPanel.btnSave.addActionListener(e -> insertOrder());
        historyPanel.btnSearch.addActionListener(e -> searchOrders());historyPanel.search.addActionListener(e -> searchOrders());
        historyPanel.btnNext.addActionListener(e -> advanceOrder());historyPanel.btnDelete.addActionListener(e -> deleteOrder());
        historyPanel.table.getSelectionModel().addListSelectionListener(e -> {
            if(!e.getValueIsAdjusting() && historyPanel.table.getSelectedRow()>=0) {
                try{long id=historyPanel.getSelectedId();historyPanel.showItems(id,orders.selectItems(id));}
                catch(SQLException ex){databaseError(ex);}
            }
        });
        salesPanel.btnRefresh.addActionListener(e -> refreshSales());
        tabs.addChangeListener(e -> {
            if(tabs.getSelectedIndex()==3)refreshOptions();
            if(tabs.getSelectedIndex()==4)searchOrders();
            if(tabs.getSelectedIndex()==5)refreshSales();
        });
    }

    public void refreshAll() {
        try {
            userPanel.showList(users.select(userPanel.search.getText().trim()));
            ArrayList<MenuCategory> categoryList=categories.select("");
            categoryPanel.showList(categories.select(categoryPanel.search.getText().trim()));
            menuPanel.setCategories(categoryList);menuPanel.showList(menus.select(menuPanel.search.getText().trim(),false));
            orderPanel.setOptions(users.select(""),menus.select("",true));
            historyPanel.showList(orders.select(historyPanel.search.getText().trim(),(String)historyPanel.status.getSelectedItem()));
            salesPanel.showDaily(orders.selectDailySales());salesPanel.showMenu(orders.selectMenuSales());
            status.setText("Oracle 연결: "+JDBCConnector.getUser()+"  |  목록의 행을 선택하면 수정·삭제할 수 있습니다. 등록할 때는 '새 입력'을 누르세요.");
        } catch(SQLException e){databaseError(e);}
    }
    private void searchUsers(){try{userPanel.showList(users.select(userPanel.search.getText().trim()));}catch(SQLException e){databaseError(e);}}
    private void searchCategories(){try{categoryPanel.showList(categories.select(categoryPanel.search.getText().trim()));}catch(SQLException e){databaseError(e);}}
    private void searchMenus(){try{menuPanel.showList(menus.select(menuPanel.search.getText().trim(),false));}catch(SQLException e){databaseError(e);}}
    private void searchOrders(){try{historyPanel.showList(orders.select(historyPanel.search.getText().trim(),(String)historyPanel.status.getSelectedItem()));}catch(SQLException e){databaseError(e);}}
    private void refreshOptions(){try{orderPanel.setOptions(users.select(""),menus.select("",true));}catch(SQLException e){databaseError(e);}}
    private void refreshSales(){try{salesPanel.showDaily(orders.selectDailySales());salesPanel.showMenu(orders.selectMenuSales());}catch(SQLException e){databaseError(e);}}

    private void insertUser() {
        try{users.insert(userPanel.getCustomer());saved("회원을 등록했습니다.");}
        catch(IllegalArgumentException e){inputError(e);}catch(SQLException e){databaseError(e);}
    }
    private void updateUser() {
        try{userPanel.requireSelection();if(users.update(userPanel.getCustomer()))saved("회원 정보를 수정했습니다.");else missing();}
        catch(IllegalArgumentException e){inputError(e);}catch(SQLException e){databaseError(e);}
    }
    private void deleteUser() {
        try{userPanel.requireSelection();long id=ViewUtil.number(userPanel.id,"회원 ID",1);
            if(confirm("회원 "+id+"을 삭제할까요?\n주문 내역이 있는 회원은 삭제할 수 없습니다.")) {
                if(users.delete(id))saved("회원을 삭제했습니다.");else missing();
            }
        }catch(IllegalArgumentException e){inputError(e);}catch(SQLException e){databaseError(e);}
    }
    private void insertCategory() {
        try{categories.insert(categoryPanel.getCategory());saved("분류를 등록했습니다.");}
        catch(IllegalArgumentException e){inputError(e);}catch(SQLException e){databaseError(e);}
    }
    private void updateCategory() {
        try{categoryPanel.requireSelection();if(categories.update(categoryPanel.getCategory()))saved("분류를 수정했습니다.");else missing();}
        catch(IllegalArgumentException e){inputError(e);}catch(SQLException e){databaseError(e);}
    }
    private void deleteCategory() {
        try{categoryPanel.requireSelection();long id=ViewUtil.number(categoryPanel.id,"분류 ID",1);
            if(confirm("분류 "+id+"을 삭제할까요?\n소속 메뉴가 있는 분류는 삭제할 수 없습니다.")) {
                if(categories.delete(id))saved("분류를 삭제했습니다.");else missing();
            }
        }catch(IllegalArgumentException e){inputError(e);}catch(SQLException e){databaseError(e);}
    }
    private void insertMenu() {
        try{menus.insert(menuPanel.getMenu());saved("메뉴를 등록했습니다.");}
        catch(IllegalArgumentException e){inputError(e);}catch(SQLException e){databaseError(e);}
    }
    private void updateMenu() {
        try{menuPanel.requireSelection();if(menus.update(menuPanel.getMenu()))saved("메뉴를 수정했습니다. 과거 주문단가는 유지됩니다.");else missing();}
        catch(IllegalArgumentException e){inputError(e);}catch(SQLException e){databaseError(e);}
    }
    private void deleteMenu() {
        try{menuPanel.requireSelection();long id=ViewUtil.number(menuPanel.id,"메뉴 ID",1);
            if(confirm("메뉴 "+id+"을 삭제할까요?\n주문에 사용된 메뉴는 판매상태를 '판매 중단'으로 변경하세요.")) {
                if(menus.delete(id))saved("메뉴를 삭제했습니다.");else missing();
            }
        }catch(IllegalArgumentException e){inputError(e);}catch(SQLException e){databaseError(e);}
    }
    private void insertOrder() {
        try {
            long id=orderPanel.getOrderId();long userId=orderPanel.getUserId();
            if(orderPanel.getItems().isEmpty())throw new IllegalArgumentException("메뉴를 하나 이상 담아 주세요.");
            orders.insert(id,userId,orderPanel.getItems());orderPanel.clearAfterSave();
            saved("주문 "+id+"을 등록했습니다.");tabs.setSelectedIndex(4);
        }catch(IllegalArgumentException e){inputError(e);}catch(SQLException e){databaseError(e);}
    }
    private void advanceOrder() {
        try{orders.advanceStatus(historyPanel.getSelectedId(),historyPanel.getSelectedStatus());saved("주문상태를 변경했습니다.");}
        catch(IllegalArgumentException e){inputError(e);}catch(SQLException e){databaseError(e);}
    }
    private void deleteOrder() {
        try{long id=historyPanel.getSelectedId();if(confirm("접수 주문 "+id+"과 주문상세를 삭제할까요?")) {
            orders.deleteReceivedOrder(id);saved("접수 주문과 주문상세를 삭제했습니다.");
        }}catch(IllegalArgumentException e){inputError(e);}catch(SQLException e){databaseError(e);}
    }
    private void saved(String message){refreshAll();JOptionPane.showMessageDialog(this,message,"처리 완료",JOptionPane.INFORMATION_MESSAGE);}
    private void missing(){JOptionPane.showMessageDialog(this,"대상이 없습니다. 목록을 새로고침하세요.");}
    private boolean confirm(String message){return JOptionPane.showConfirmDialog(this,message,"삭제 확인",JOptionPane.YES_NO_OPTION,JOptionPane.QUESTION_MESSAGE)==JOptionPane.YES_OPTION;}
    private void inputError(IllegalArgumentException e){JOptionPane.showMessageDialog(this,e.getMessage(),"입력 확인",JOptionPane.WARNING_MESSAGE);}
    private void databaseError(SQLException e) {
        String message=e.getMessage();
        if(e.getErrorCode()==1)message="이미 사용 중인 ID입니다. 다른 ID를 입력해 주세요.";
        else if(e.getErrorCode()==2292)message="다른 자료에서 사용 중이므로 삭제할 수 없습니다.\n연결된 주문 또는 메뉴를 확인하세요. 메뉴는 판매 중단으로 변경할 수 있습니다.";
        else if(e.getErrorCode()==2291)message="선택한 회원 또는 분류가 존재하지 않습니다. 목록을 새로고침하세요.";
        else if(e.getErrorCode()==2290 || e.getErrorCode()==1400 || e.getErrorCode()==1438 || e.getErrorCode()==12899)
            message="입력값이 테이블의 필수값·길이·허용 범위를 만족하지 않습니다.\n"+e.getMessage();
        status.setText("처리 확인이 필요합니다. 새로고침 또는 접속 설정을 확인하세요.");
        JOptionPane.showMessageDialog(this,message,"데이터베이스 처리 확인",JOptionPane.ERROR_MESSAGE);
    }
}
