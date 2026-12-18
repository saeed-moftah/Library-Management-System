
package library;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class LibraryMainWindow extends JFrame {

    // الألوان الرئيسية
    private final Color NAVY = new Color(20, 34, 61);
    private final Color NAVY2 = new Color(29, 48, 82);
    private final Color GOLD = new Color(207, 169, 91);
    private final Color BLUE = new Color(52, 120, 220);
    private final Color GREEN = new Color(37, 145, 111);
    private final Color BG = new Color(244, 246, 250);
    private final Color WHITE = Color.WHITE;
    private final Color TEXT = new Color(48, 59, 76);

    private CardLayout cardLayout = new CardLayout();
    private JPanel contentPanel = new JPanel(cardLayout);

    private JTable booksTable;
    private JTable finesTable;
    private JTable recentTable;

    private JLabel booksCount;
    private JLabel studentsCount;
    private JLabel borrowCount;
    private JLabel finesCount;

    private JButton activeButton;

    public LibraryMainWindow() {

        setTitle("نظام إدارة المكتبة");
        setSize(1250, 780);
        setMinimumSize(new Dimension(1050, 650));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG);

        contentPanel.setBackground(BG);

        contentPanel.add(createDashboard(), "الرئيسية");
        contentPanel.add(createBooksPage(), "الكتب");
        contentPanel.add(createStudentsPage(), "الطلاب");
        contentPanel.add(createBorrowPage(), "الاستعارة");
        contentPanel.add(createReturnPage(), "الإرجاع");
        contentPanel.add(createFinesPage(), "الغرامات");
        contentPanel.add(createSettingsPage(), "الإعدادات");

        add(createSidebar(), BorderLayout.EAST);
        add(createMainArea(), BorderLayout.CENTER);

        loadBooks();
        loadFines();
        loadDashboard();

        cardLayout.show(contentPanel, "الرئيسية");
    }

    // =========================
    // القائمة الجانبية
    // =========================

    private JPanel createSidebar() {

        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setBackground(NAVY);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(25, 15, 20, 15));

        JLabel logo = new JLabel("  📚");
        logo.setFont(new Font("Arial", Font.PLAIN, 35));
        logo.setForeground(GOLD);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel libraryName = new JLabel("مكتبة المعرفة");
        libraryName.setFont(new Font("Arial", Font.BOLD, 21));
        libraryName.setForeground(WHITE);
        libraryName.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("نظام إدارة المكتبة");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 12));
        subtitle.setForeground(new Color(190, 200, 215));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(libraryName);
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(subtitle);
        sidebar.add(Box.createVerticalStrut(40));

        String[][] items = {
            {"⌂", "الرئيسية"},
            {"▤", "الكتب"},
            {"♙", "الطلاب"},
            {"↗", "الاستعارة"},
            {"↙", "الإرجاع"},
            {"د.ل", "الغرامات"},
            {"⚙", "الإعدادات"}
        };

        for (String[] item : items) {

            JButton button = new JButton(item[0] + "     " + item[1]);

            button.setFont(new Font("Arial", Font.BOLD, 15));
            button.setForeground(new Color(225, 230, 240));
            button.setBackground(NAVY);
            button.setHorizontalAlignment(SwingConstants.RIGHT);
            button.setFocusPainted(false);
            button.setBorder(BorderFactory.createEmptyBorder(14, 15, 14, 15));
            button.setMaximumSize(new Dimension(205, 49));
            button.setAlignmentX(Component.CENTER_ALIGNMENT);
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));

            button.addActionListener(e -> {

                cardLayout.show(contentPanel, item[1]);

                if (activeButton != null) {
                    activeButton.setBackground(NAVY);
                }

                button.setBackground(NAVY2);
                activeButton = button;

                if (item[1].equals("الرئيسية")) {
                    loadDashboard();
                }

                if (item[1].equals("الكتب")) {
                    loadBooks();
                }

                if (item[1].equals("الغرامات")) {
                    loadFines();
                }
            });

            sidebar.add(button);
            sidebar.add(Box.createVerticalStrut(8));

            if (item[1].equals("الرئيسية")) {
                activeButton = button;
                button.setBackground(NAVY2);
            }
        }

        sidebar.add(Box.createVerticalGlue());

        JLabel footer = new JLabel("إدارة المكتبة © 2026");
        footer.setForeground(new Color(170, 180, 200));
        footer.setFont(new Font("Arial", Font.PLAIN, 11));
        footer.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(footer);

        return sidebar;
    }

    // =========================
    // المنطقة الرئيسية
    // =========================

    private JPanel createMainArea() {

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(BG);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(WHITE);
        header.setBorder(BorderFactory.createEmptyBorder(18, 30, 18, 30));

        JLabel welcome = new JLabel("مرحباً بك في نظام إدارة المكتبة");
        welcome.setFont(new Font("Arial", Font.BOLD, 19));
        welcome.setForeground(NAVY);

        JLabel admin = new JLabel("أمين المكتبة  ●");
        admin.setFont(new Font("Arial", Font.BOLD, 13));
        admin.setForeground(GREEN);

        header.add(welcome, BorderLayout.EAST);
        header.add(admin, BorderLayout.WEST);

        main.add(header, BorderLayout.NORTH);
        main.add(contentPanel, BorderLayout.CENTER);

        return main;
    }

    // =========================
    // لوحة التحكم
    // =========================

    private JPanel createDashboard() {

        JPanel panel = new JPanel(new BorderLayout(15, 25));
        panel.setBackground(BG);
        panel.setBorder(BorderFactory.createEmptyBorder(28, 30, 25, 30));

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(BG);

        JLabel title = heading("لوحة التحكم");
        JLabel description = normalLabel("نظرة عامة على حركة المكتبة");

        JPanel titles = new JPanel();
        titles.setBackground(BG);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(title);
        titles.add(Box.createVerticalStrut(7));
        titles.add(description);

        top.add(titles, BorderLayout.EAST);

        panel.add(top, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(15, 20));
        center.setBackground(BG);

        JPanel stats = new JPanel(new GridLayout(1, 4, 15, 15));
        stats.setBackground(BG);

        booksCount = new JLabel("0");
        studentsCount = new JLabel("0");
        borrowCount = new JLabel("0");
        finesCount = new JLabel("0");

        stats.add(createStatCard("إجمالي الكتب", "▤", booksCount, BLUE));
        stats.add(createStatCard("الطلاب", "♙", studentsCount, GREEN));
        stats.add(createStatCard("الاستعارات الحالية", "↗", borrowCount, GOLD));
        stats.add(createStatCard("الغرامات", "د.ل", finesCount, new Color(190, 100, 80)));

        center.add(stats, BorderLayout.NORTH);

        JPanel lower = new JPanel(new BorderLayout(15, 10));
        lower.setBackground(BG);

        JLabel recentTitle = heading("آخر عمليات الاستعارة");
        lower.add(recentTitle, BorderLayout.NORTH);

        recentTable = createTable(
            "رقم الاستعارة",
            "اسم الطالب",
            "عنوان الكتاب",
            "تاريخ الاستعارة",
            "تاريخ الإرجاع"
        );

        lower.add(new JScrollPane(recentTable), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 8));
        actions.setBackground(BG);

        JButton addBook = createButton("＋ إضافة كتاب", GREEN);
        JButton addStudent = createButton("＋ تسجيل طالب", BLUE);
        JButton borrow = createButton("استعارة كتاب", GOLD);
        JButton settings = createButton("إعدادات المكتبة", BLUE);
        
        addBook.addActionListener(e -> cardLayout.show(contentPanel, "الكتب"));
        addStudent.addActionListener(e -> cardLayout.show(contentPanel, "الطلاب"));
        borrow.addActionListener(e -> cardLayout.show(contentPanel, "الاستعارة"));

        actions.add(addBook);
        actions.add(addStudent);
        actions.add(borrow);
        actions.add(settings);
        
        lower.add(actions, BorderLayout.SOUTH);

        center.add(lower, BorderLayout.CENTER);

        panel.add(center, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createStatCard(
        String title, String icon, JLabel value, Color color) {

        JPanel card = new JPanel(new BorderLayout(8, 12));
        card.setBackground(WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 233, 240)),
            BorderFactory.createEmptyBorder(18, 15, 18, 15)
        ));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Arial", Font.BOLD, 25));
        iconLabel.setForeground(color);

        JLabel name = new JLabel(title);
        name.setFont(new Font("Arial", Font.BOLD, 13));
        name.setForeground(TEXT);
        name.setHorizontalAlignment(SwingConstants.RIGHT);

        value.setFont(new Font("Arial", Font.BOLD, 27));
        value.setForeground(NAVY);
        value.setHorizontalAlignment(SwingConstants.RIGHT);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(WHITE);
        top.add(iconLabel, BorderLayout.WEST);
        top.add(name, BorderLayout.EAST);

        card.add(top, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);

        return card;
    }

    // =========================
    // إدارة الكتب
    // =========================

    private JPanel createBooksPage() {

        JPanel panel = createPage("إدارة الكتب",
            "إضافة الكتب ومتابعة حالتها داخل المكتبة");

        JTextField title = createField(16);
        JTextField author = createField(16);

        JPanel form = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 15));
        form.setBackground(WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        form.add(normalLabel("عنوان الكتاب"));
        form.add(title);
        form.add(normalLabel("المؤلف"));
        form.add(author);

        JButton add = createButton("إضافة كتاب", GREEN);
        form.add(add);

        add.addActionListener(e -> {

            try {

                if (title.getText().trim().isEmpty()) {
                    showMessage("يرجى إدخال عنوان الكتاب");
                    return;
                }

                new BookDAO().addBook(
                    title.getText().trim(),
                    author.getText().trim()
                );

                showMessage("تمت إضافة الكتاب بنجاح");

                title.setText("");
                author.setText("");

                loadBooks();
                loadDashboard();

            } catch (Exception ex) {
                showError(ex);
            }
        });

        booksTable = createTable(
            "رقم الكتاب",
            "عنوان الكتاب",
            "المؤلف",
            "الحالة"
        );

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(booksTable), BorderLayout.CENTER);

        return panel;
    }

    // =========================
    // تسجيل الطلاب
    // =========================

    private JPanel createStudentsPage() {

        JPanel panel = createPage("إدارة الطلاب",
            "تسجيل بيانات الطلاب في المكتبة");

        JPanel form = new JPanel(new GridLayout(4, 2, 15, 15));
        form.setBackground(WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(30, 80, 30, 80));

        JTextField name = createField(18);
        JTextField phone = createField(18);
        JTextField number = createField(18);

        form.add(normalLabel("اسم الطالب"));
        form.add(name);

        form.add(normalLabel("رقم الهاتف"));
        form.add(phone);

        form.add(normalLabel("الرقم الدراسي"));
        form.add(number);

        JButton add = createButton("تسجيل الطالب", GREEN);
        form.add(new JLabel(""));
        form.add(add);

        add.addActionListener(e -> {

            try {

                if (name.getText().trim().isEmpty()
                    || number.getText().trim().isEmpty()) {

                    showMessage("يرجى إدخال اسم الطالب والرقم الدراسي");
                    return;
                }

                new StudentDAO().addStudent(
                    name.getText().trim(),
                    phone.getText().trim(),
                    number.getText().trim()
                );

                showMessage("تم تسجيل الطالب بنجاح");

                name.setText("");
                phone.setText("");
                number.setText("");

                loadDashboard();

            } catch (Exception ex) {
                showError(ex);
            }
        });

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(BG);
        wrapper.add(form);

        panel.add(wrapper, BorderLayout.CENTER);

        return panel;
    }

    // =========================
    // استعارة الكتب
    // =========================

    private JPanel createBorrowPage() {

        JPanel panel = createPage("استعارة كتاب",
            "تنفيذ عملية استعارة جديدة");

        JTextField studentNumber = createField(20);
        JTextField bookId = createField(20);

        JPanel form = new JPanel(new GridLayout(3, 2, 18, 18));
        form.setBackground(WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(35, 90, 35, 90));

        form.add(normalLabel("الرقم الدراسي للطالب"));
        form.add(studentNumber);

        form.add(normalLabel("رقم الكتاب"));
        form.add(bookId);

        JButton borrow = createButton("تأكيد الاستعارة", GREEN);

        form.add(new JLabel(""));
        form.add(borrow);

        borrow.addActionListener(e -> {

            try {

                if (studentNumber.getText().trim().isEmpty()
                    || bookId.getText().trim().isEmpty()) {

                    showMessage("يرجى إدخال الرقم الدراسي ورقم الكتاب");
                    return;
                }

                int book = Integer.parseInt(bookId.getText().trim());
                int student;

                String sql =
                    "SELECT StudentId FROM Students WHERE StudentNumber = ?";

                try (Connection con = DBConnection.getConnection();
                     PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, studentNumber.getText().trim());

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            showMessage("الطالب غير موجود");
                            return;
                        }

                        student = rs.getInt("StudentId");
                    }
                }

               boolean success = new BorrowingDAO().borrowBook(student, book);

                         if (success) {
                showMessage("تمت الاستعارة بنجاح");
                        loadBooks();
                        loadDashboard();
                  } else {
                showMessage("تعذرت الاستعارة! الكتاب غير متاح أو بيانات الطالب غير صحيحة.");
                         }

                studentNumber.setText("");
                bookId.setText("");

                loadBooks();
                loadDashboard();

            } catch (NumberFormatException ex) {

                showMessage("يرجى إدخال أرقام صحيحة");

            } catch (Exception ex) {
                showError(ex);
            }
        });

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(BG);
        wrapper.add(form);

        panel.add(wrapper, BorderLayout.CENTER);

        return panel;
    }

    // =========================
    // إرجاع الكتب
    // =========================

    private JPanel createReturnPage() {

        JPanel panel = createPage("إرجاع كتاب",
            "تسجيل إرجاع الكتب المستعارة");

        JTextField borrowingId = createField(20);

        JPanel form = new JPanel(new GridLayout(2, 2, 18, 18));
        form.setBackground(WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(35, 100, 35, 100));

        form.add(normalLabel("رقم عملية الاستعارة"));
        form.add(borrowingId);

        JButton returnButton = createButton("تأكيد الإرجاع", GREEN);

        form.add(new JLabel(""));
        form.add(returnButton);

        returnButton.addActionListener(e -> {

            try {

                int id = Integer.parseInt(borrowingId.getText().trim());

               boolean success = new BorrowingDAO().returnBook(id);

                 if (success) {
              showMessage("تم إرجاع الكتاب بنجاح");
              loadBooks();
              loadFines();
              loadDashboard();
                   } else {
              showMessage("تعذر إرجاع الكتاب! تأكد من رقم الاستعارة وأن الكتاب لم يُرجع سابقاً.");
             }
                borrowingId.setText("");

                loadBooks();
                loadFines();
                loadDashboard();

            } catch (NumberFormatException ex) {

                showMessage("يرجى إدخال رقم استعارة صحيح");

            } catch (Exception ex) {
                showError(ex);
            }
        });

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(BG);
        wrapper.add(form);

        panel.add(wrapper, BorderLayout.CENTER);

        return panel;
    }

    // =========================
    // الغرامات
    // =========================

    private JPanel createFinesPage() {

        JPanel panel = createPage("إدارة الغرامات",
            "متابعة الغرامات الناتجة عن التأخير");

        finesTable = createTable(
            "رقم الغرامة",
            "رقم الاستعارة",
            "أيام التأخير",
            "قيمة الغرامة"
        );

        panel.add(new JScrollPane(finesTable), BorderLayout.CENTER);

        return panel;
    }

    // =========================
    // إعدادات المكتبة
    // =========================

    
private JPanel createSettingsPage() {

    JPanel panel = createPage("إعدادات المكتبة",
        "التحكم في مدة الاستعارة والغرامات");

    JPanel form = new JPanel(new GridBagLayout());
    form.setBackground(Color.WHITE);
    form.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(15, 15, 15, 15);
    gbc.fill = GridBagConstraints.HORIZONTAL;

    JLabel title = new JLabel("إعدادات نظام المكتبة");
    title.setFont(new Font("Arial", Font.BOLD, 24));
    title.setForeground(NAVY);

    JLabel daysLabel = new JLabel("مدة الاستعارة (بالأيام):");
    daysLabel.setFont(new Font("Arial", Font.BOLD, 17));

    JTextField daysField = new JTextField(15);
    daysField.setFont(new Font("Arial", Font.PLAIN, 17));

    JLabel fineLabel = new JLabel("الغرامة اليومية (دينار):");
    fineLabel.setFont(new Font("Arial", Font.BOLD, 17));

    JTextField fineField = new JTextField(15);
    fineField.setFont(new Font("Arial", Font.PLAIN, 17));

    SettingsDAO dao = new SettingsDAO();

    daysField.setText(String.valueOf(dao.getBorrowingDays()));
    fineField.setText(String.valueOf(dao.getDailyFine()));

    JButton saveButton = createButton("حفظ الإعدادات", GREEN);
    JButton refreshButton = createButton("تحديث البيانات", BLUE);

    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.gridwidth = 2;
    form.add(title, gbc);

    gbc.gridwidth = 1;
    gbc.gridy = 1;
    gbc.gridx = 0;
    form.add(daysLabel, gbc);

    gbc.gridx = 1;
    form.add(daysField, gbc);

    gbc.gridy = 2;
    gbc.gridx = 0;
    form.add(fineLabel, gbc);

    gbc.gridx = 1;
    form.add(fineField, gbc);

    gbc.gridx = 0;
    gbc.gridy = 3;
    form.add(saveButton, gbc);

    gbc.gridx = 1;
    form.add(refreshButton, gbc);

    saveButton.addActionListener(e -> {
        try {
            int days = Integer.parseInt(daysField.getText().trim());
            double fine = Double.parseDouble(fineField.getText().trim());

            if (days <= 0 || fine < 0) {
                JOptionPane.showMessageDialog(panel,
                    "أدخل مدة موجبة وغرامة غير سالبة");
                return;
            }

            if (dao.saveSettings(days, fine)) {
                JOptionPane.showMessageDialog(panel,
                    "تم حفظ الإعدادات بنجاح");
            } else {
                JOptionPane.showMessageDialog(panel,
                    "تعذر حفظ الإعدادات");
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(panel,
                "يرجى إدخال أرقام صحيحة");
        }
    });

    refreshButton.addActionListener(e -> {
        daysField.setText(String.valueOf(dao.getBorrowingDays()));
        fineField.setText(String.valueOf(dao.getDailyFine()));

        JOptionPane.showMessageDialog(panel,
            "تم تحديث الإعدادات");
    });

    panel.add(form, BorderLayout.CENTER);

    return panel;
}


    // =========================
    // تصميم الصفحات
    // =========================

    private JPanel createPage(String title, String description) {

        JPanel panel = new JPanel(new BorderLayout(15, 20));
        panel.setBackground(BG);
        panel.setBorder(BorderFactory.createEmptyBorder(28, 30, 30, 30));

        JPanel headingPanel = new JPanel();
        headingPanel.setBackground(BG);
        headingPanel.setLayout(new BoxLayout(
            headingPanel, BoxLayout.Y_AXIS
        ));

        JLabel heading = heading(title);
        JLabel sub = normalLabel(description);

        headingPanel.add(heading);
        headingPanel.add(Box.createVerticalStrut(8));
        headingPanel.add(sub);

        panel.add(headingPanel, BorderLayout.NORTH);

        return panel;
    }

    private JLabel heading(String text) {

        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 25));
        label.setForeground(NAVY);
        label.setHorizontalAlignment(SwingConstants.RIGHT);

        return label;
    }

    private JLabel normalLabel(String text) {

        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.PLAIN, 14));
        label.setForeground(TEXT);

        return label;
    }

    private JTextField createField(int columns) {

        JTextField field = new JTextField(columns);
        field.setFont(new Font("Arial", Font.PLAIN, 15));
        field.setPreferredSize(new Dimension(190, 38));
        field.setHorizontalAlignment(SwingConstants.RIGHT);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 225, 235)),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        return field;
    }

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setForeground(WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(11, 18, 11, 18));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private JTable createTable(String... columns) {

        JTable table = new JTable(
            new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            }
        );

        table.setRowHeight(35);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setForeground(TEXT);
        table.setBackground(WHITE);
        table.setSelectionBackground(new Color(225, 235, 245));
        table.setSelectionForeground(NAVY);
        table.setGridColor(new Color(235, 238, 243));
        table.setShowVerticalLines(false);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Arial", Font.BOLD, 13));
        header.setBackground(NAVY);
        header.setForeground(WHITE);
        header.setPreferredSize(new Dimension(0, 40));

        return table;
    }

    // =========================
    // تحميل الكتب من قاعدة البيانات
    // =========================

    private void loadBooks() {

        if (booksTable == null) return;

        DefaultTableModel model =
            (DefaultTableModel) booksTable.getModel();

        model.setRowCount(0);

        String sql =
            "SELECT BookId, Title, Author, IsAvailable FROM Books";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                model.addRow(new Object[]{
                    rs.getInt("BookId"),
                    rs.getString("Title"),
                    rs.getString("Author"),
                    rs.getBoolean("IsAvailable") ? "متاح" : "مستعار"
                });
            }

        } catch (Exception ex) {
            showError(ex);
        }
    }

    // =========================
    // تحميل الغرامات
    // =========================

    private void loadFines() {

        if (finesTable == null) return;

        DefaultTableModel model =
            (DefaultTableModel) finesTable.getModel();

        model.setRowCount(0);

        String sql =
            "SELECT FineId, BorrowingId, LateDays, TotalFine FROM Fines";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                model.addRow(new Object[]{
                    rs.getInt("FineId"),
                    rs.getInt("BorrowingId"),
                    rs.getInt("LateDays"),
                    rs.getBigDecimal("TotalFine")
                });
            }

        } catch (Exception ex) {
            showError(ex);
        }
    }

    // =========================
    // إحصائيات لوحة التحكم
    // =========================

    private void loadDashboard() {

        try (Connection con = DBConnection.getConnection()) {

            booksCount.setText(
                getCount(con, "SELECT COUNT(*) FROM Books")
            );

            studentsCount.setText(
                getCount(con, "SELECT COUNT(*) FROM Students")
            );

            borrowCount.setText(
                getCount(con,
                    "SELECT COUNT(*) FROM Borrowings "
                    + "WHERE ActualReturnDate IS NULL")
            );

            finesCount.setText(
                getCount(con, "SELECT COUNT(*) FROM Fines")
            );

            loadRecentBorrowings(con);

        } catch (Exception ex) {
            showError(ex);
        }
    }

    private String getCount(Connection con, String sql)
        throws SQLException {

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return String.valueOf(rs.getInt(1));
            }
        }

        return "0";
    }

    // =========================
    // آخر عمليات الاستعارة
    // =========================

    private void loadRecentBorrowings(Connection con)
        throws SQLException {

        if (recentTable == null) return;

        DefaultTableModel model =
            (DefaultTableModel) recentTable.getModel();

        model.setRowCount(0);

        String sql =
            "SELECT TOP 10 B.BorrowingId, P.Name, BK.Title, "
            + "B.BorrowDate, B.DueDate "
            + "FROM Borrowings B "
            + "INNER JOIN Students S ON B.StudentId = S.StudentId "
            + "INNER JOIN Persons P ON S.StudentId = P.PersonId "
            + "INNER JOIN Books BK ON B.BookId = BK.BookId "
            + "ORDER BY B.BorrowingId DESC";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                model.addRow(new Object[]{
                    rs.getInt("BorrowingId"),
                    rs.getString("Name"),
                    rs.getString("Title"),
                    rs.getDate("BorrowDate"),
                    rs.getDate("DueDate")
                });
            }
        }
    }

    // =========================
    // رسائل النظام
    // =========================

    private void showMessage(String message) {

        JOptionPane.showMessageDialog(
            this,
            message,
            "نظام إدارة المكتبة",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void showError(Exception ex) {

        JOptionPane.showMessageDialog(
            this,
            "حدث خطأ: " + ex.getMessage(),
            "خطأ",
            JOptionPane.ERROR_MESSAGE
        );
    }

    // =========================
    // تشغيل الواجهة
    // =========================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new LibraryMainWindow().setVisible(true);
        });
   }
    
    
private JPanel createSettingsPanel() {

    JPanel panel = new JPanel(new GridBagLayout());
    panel.setBackground(new Color(245, 247, 250));

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(12, 12, 12, 12);
    gbc.fill = GridBagConstraints.HORIZONTAL;

    JLabel title = new JLabel("إعدادات المكتبة");
    title.setFont(new Font("Arial", Font.BOLD, 26));

    JTextField daysField = new JTextField(15);
    JTextField fineField = new JTextField(15);

    SettingsDAO dao = new SettingsDAO();

    daysField.setText(String.valueOf(dao.getBorrowingDays()));
    fineField.setText(String.valueOf(dao.getDailyFine()));

    JButton saveButton = new JButton("حفظ الإعدادات");

    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.gridwidth = 2;
    panel.add(title, gbc);

    gbc.gridwidth = 1;
    gbc.gridy = 1;
    panel.add(new JLabel("مدة الاستعارة بالأيام:"), gbc);

    gbc.gridx = 1;
    panel.add(daysField, gbc);

    gbc.gridx = 0;
    gbc.gridy = 2;
    panel.add(new JLabel("الغرامة اليومية بالدينار:"), gbc);

    gbc.gridx = 1;
    panel.add(fineField, gbc);

    gbc.gridx = 0;
    gbc.gridy = 3;
    gbc.gridwidth = 2;
    panel.add(saveButton, gbc);

    saveButton.addActionListener(e -> {
        try {
            int days = Integer.parseInt(daysField.getText());
            double fine = Double.parseDouble(fineField.getText());

            if (dao.saveSettings(days, fine)) {
                JOptionPane.showMessageDialog(panel,
                    "تم حفظ الإعدادات بنجاح");
            } else {
                JOptionPane.showMessageDialog(panel,
                    "تعذر حفظ الإعدادات");
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(panel,
                "يرجى إدخال أرقام صحيحة");
        }
    });

    return panel;
}

}
