package View.Admin;

/**
 * Menu điều hướng của cửa sổ Admin. Toàn bộ giao diện nằm ở
 * {@link View.Common.SideNav} (dùng chung cho Quản trị và Khách hàng);
 * lớp này chỉ giữ lại tên/kiểu cũ để file .form và Menu.java không đổi.
 */
public class ListMenu extends View.Common.SideNav {

    public void addEventMenuSelected(View.Customers.EventMenuSelected event) {
        setSelectionHandler(event == null ? null : event::selected);
    }
}
