package view;

import controller.AdminController;
import controller.AuthController;
import controller.BookingController;
import controller.MovieController;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import model.booking.Booking;
import model.catalog.Cinema;
import model.catalog.Movie;
import model.catalog.Screen;
import model.catalog.Seat;
import model.catalog.Show;
import model.catalog.User;
import model.catalog.UserRole;
import model.pricing.WeekdayPricingStrategy;
import model.pricing.WeekendPricingStrategy;
import model.service.MovieBookingService;

public class SwingView {
    private static final String CARD_AUTH = "auth";
    private static final String CARD_CUSTOMER = "customer";
    private static final String CARD_ADMIN = "admin";

    private final MovieBookingService service = MovieBookingService.getInstance();
    private final AuthController authController = new AuthController(service);
    private final MovieController movieController = new MovieController(service);
    private final BookingController bookingController = new BookingController(service);
    private final AdminController adminController = new AdminController(service);

    private final DateTimeFormatter showFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
    private final DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    private JFrame frame;
    private CardLayout appCards;
    private JPanel appRoot;

    private User loggedInUser;

    private DefaultTableModel movieTableModel;
    private DefaultListModel<Seat> seatListModel;
    private JList<Seat> seatList;
    private JTextField cardField;
    private JTextField cvvField;
    private JTextField promoField;
    private JComboBox<String> showSelector;
    private DefaultTableModel bookingTableModel;

    private DefaultTableModel adminMovieTableModel;
    private DefaultTableModel adminShowTableModel;
    private DefaultTableModel adminCustomerTableModel;
    private JComboBox<String> adminMovieIdCombo;
    private JComboBox<String> adminScreenIdCombo;

    public void launch() {
        seedDataIfNeeded();
        setLookAndFeel();
        buildUi();
        frame.setVisible(true);
    }

    private void setLookAndFeel() {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
            UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 13));
        } catch (Exception ignored) {
        }
    }

    private void buildUi() {
        frame = new JFrame("Movie Ticket Booking System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(1200, 780));
        frame.setLocationRelativeTo(null);

        appCards = new CardLayout();
        appRoot = new JPanel(appCards);
        appRoot.add(buildAuthPanel(), CARD_AUTH);
        appRoot.add(buildCustomerPanel(), CARD_CUSTOMER);
        appRoot.add(buildAdminPanel(), CARD_ADMIN);

        frame.setContentPane(appRoot);
        appCards.show(appRoot, CARD_AUTH);
    }

    private JPanel buildAuthPanel() {
        GradientPanel shell = new GradientPanel(new Color(14, 37, 66), new Color(29, 83, 120));
        shell.setLayout(new GridBagLayout());

        RoundedPanel card = new RoundedPanel(new Color(255, 255, 255, 235), 24);
        card.setLayout(new BorderLayout(16, 16));
        card.setPreferredSize(new Dimension(950, 500));
        card.setBorder(BorderFactory.createEmptyBorder(26, 26, 26, 26));

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        JLabel title = new JLabel("CineVerse Booking Console");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(18, 42, 78));
        JLabel subtitle = new JLabel("Secure booking, real-time seats, admin control");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(70, 90, 120));
        heading.add(title, BorderLayout.NORTH);
        heading.add(subtitle, BorderLayout.SOUTH);

        JPanel forms = new JPanel(new GridLayout(1, 2, 18, 18));
        forms.setOpaque(false);

        JPanel register = buildAuthCard("Create Account");
        JTextField regName = styledTextField();
        JTextField regEmail = styledTextField();
        JPasswordField regPass = styledPasswordField();
        JButton regBtn = createPrimaryButton("Register Customer");
        addFormRow(register, 0, "Name", regName);
        addFormRow(register, 1, "Email", regEmail);
        addFormRow(register, 2, "Password", regPass);
        addButtonRow(register, 3, regBtn);

        regBtn.addActionListener(e -> {
            User user = authController.register(regName.getText().trim(), regEmail.getText().trim(), new String(regPass.getPassword()));
            info("Registered successfully: " + user.getId());
            regName.setText("");
            regEmail.setText("");
            regPass.setText("");
        });

        JPanel login = buildAuthCard("Login");
        JTextField loginEmail = styledTextField();
        JPasswordField loginPass = styledPasswordField();
        JComboBox<UserRole> roleCombo = new JComboBox<>(UserRole.values());
        styleCombo(roleCombo);
        JButton loginBtn = createAccentButton("Enter Dashboard");
        addFormRow(login, 0, "Email", loginEmail);
        addFormRow(login, 1, "Password", loginPass);
        addFormRow(login, 2, "Role", roleCombo);
        addButtonRow(login, 3, loginBtn);

        loginBtn.addActionListener(e -> {
            Optional<User> user = authController.login(loginEmail.getText().trim(), new String(loginPass.getPassword()));
            if (user.isEmpty() || user.get().getRole() != roleCombo.getSelectedItem()) {
                error("Invalid credentials or blocked customer.");
                return;
            }
            loggedInUser = user.get();
            if (loggedInUser.getRole() == UserRole.CUSTOMER) {
                refreshCustomerViews();
                appCards.show(appRoot, CARD_CUSTOMER);
            } else {
                refreshAdminViews();
                appCards.show(appRoot, CARD_ADMIN);
            }
        });

        forms.add(register);
        forms.add(login);

        card.add(heading, BorderLayout.NORTH);
        card.add(forms, BorderLayout.CENTER);

        shell.add(card, centeredGbc());
        return shell;
    }

    private JPanel buildCustomerPanel() {
        GradientPanel shell = new GradientPanel(new Color(10, 37, 64), new Color(18, 94, 124));
        shell.setLayout(new BorderLayout(14, 14));
        shell.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        shell.add(buildHeader("Customer Dashboard"), BorderLayout.NORTH);

        JPanel contentWrap = new JPanel(new BorderLayout(12, 12));
        contentWrap.setOpaque(false);

        RoundedPanel nav = new RoundedPanel(new Color(16, 29, 54, 210), 18);
        nav.setLayout(new GridLayout(6, 1, 8, 8));
        nav.setBorder(BorderFactory.createEmptyBorder(16, 14, 16, 14));
        nav.setPreferredSize(new Dimension(220, 0));

        CardLayout cards = new CardLayout();
        RoundedPanel body = new RoundedPanel(new Color(255, 255, 255, 240), 18);
        body.setLayout(cards);
        body.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        body.add(buildMovieTab(), "movies");
        body.add(buildBookingTab(), "book");
        body.add(buildMyBookingsTab(), "my");

        nav.add(createNavButton("Movies", e -> cards.show(body, "movies")));
        nav.add(createNavButton("Book Tickets", e -> cards.show(body, "book")));
        nav.add(createNavButton("My Bookings", e -> cards.show(body, "my")));
        nav.add(new JLabel(""));
        nav.add(new JLabel(""));
        nav.add(createLogoutButton());

        contentWrap.add(nav, BorderLayout.WEST);
        contentWrap.add(body, BorderLayout.CENTER);
        shell.add(contentWrap, BorderLayout.CENTER);
        return shell;
    }

    private JPanel buildAdminPanel() {
        GradientPanel shell = new GradientPanel(new Color(31, 25, 53), new Color(72, 48, 107));
        shell.setLayout(new BorderLayout(14, 14));
        shell.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        shell.add(buildHeader("Admin Control Room"), BorderLayout.NORTH);

        JPanel contentWrap = new JPanel(new BorderLayout(12, 12));
        contentWrap.setOpaque(false);

        RoundedPanel nav = new RoundedPanel(new Color(20, 16, 36, 210), 18);
        nav.setLayout(new GridLayout(6, 1, 8, 8));
        nav.setBorder(BorderFactory.createEmptyBorder(16, 14, 16, 14));
        nav.setPreferredSize(new Dimension(220, 0));

        CardLayout cards = new CardLayout();
        RoundedPanel body = new RoundedPanel(new Color(255, 255, 255, 240), 18);
        body.setLayout(cards);
        body.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        body.add(buildAdminMoviesTab(), "movies");
        body.add(buildAdminShowsTab(), "shows");
        body.add(buildAdminCustomersTab(), "customers");

        nav.add(createNavButton("Manage Movies", e -> cards.show(body, "movies")));
        nav.add(createNavButton("Manage Shows", e -> cards.show(body, "shows")));
        nav.add(createNavButton("Customers", e -> cards.show(body, "customers")));
        nav.add(new JLabel(""));
        nav.add(new JLabel(""));
        nav.add(createLogoutButton());

        contentWrap.add(nav, BorderLayout.WEST);
        contentWrap.add(body, BorderLayout.CENTER);
        shell.add(contentWrap, BorderLayout.CENTER);
        return shell;
    }

    private JPanel buildMovieTab() {
        JPanel panel = standardContentPanel("Now Showing");
        movieTableModel = new DefaultTableModel(new Object[]{"Movie ID", "Title", "Duration (mins)"}, 0);
        JTable table = styledTable(movieTableModel);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton refresh = createSecondaryButton("Refresh Movies");
        refresh.addActionListener(e -> refreshMovies());
        panel.add(bottomButtonBar(refresh), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildBookingTab() {
        JPanel panel = standardContentPanel("Create Booking");

        JPanel top = new JPanel(new GridLayout(2, 3, 10, 10));
        top.setOpaque(false);

        showSelector = new JComboBox<>();
        styleCombo(showSelector);
        cardField = styledTextField();
        cvvField = styledTextField();
        promoField = styledTextField();

        JButton loadSeats = createSecondaryButton("Load Seats");
        JButton bookBtn = createAccentButton("Confirm Booking");

        top.add(labeled("Show", showSelector));
        top.add(labeled("Card Number", cardField));
        top.add(labeled("CVV", cvvField));
        top.add(labeled("Promo Code", promoField));
        top.add(loadSeats);
        top.add(bookBtn);

        seatListModel = new DefaultListModel<>();
        seatList = new JList<>(seatListModel);
        seatList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        seatList.setBackground(new Color(250, 252, 255));
        seatList.setFixedCellHeight(28);
        seatList.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        seatList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel c = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                Seat seat = (Seat) value;
                c.setText(seat.getId() + "   |   " + seat.getType() + "   |   " + seat.getStatus());
                return c;
            }
        });

        loadSeats.addActionListener(e -> loadAvailableSeats());
        bookBtn.addActionListener(e -> bookSelectedSeats());

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(seatList), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildMyBookingsTab() {
        JPanel panel = standardContentPanel("My Bookings");
        bookingTableModel = new DefaultTableModel(new Object[]{"Booking ID", "Movie", "Seats", "Amount", "State"}, 0);
        JTable table = styledTable(bookingTableModel);

        JButton refresh = createSecondaryButton("Refresh");
        JButton cancel = createPrimaryButton("Cancel Selected");
        refresh.addActionListener(e -> refreshBookings());
        cancel.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                error("Select a booking row first.");
                return;
            }
            String bookingId = String.valueOf(bookingTableModel.getValueAt(row, 0));
            boolean ok = bookingController.cancelBooking(loggedInUser, bookingId);
            if (!ok) {
                error("Cancellation failed.");
                return;
            }
            info("Booking cancelled.");
            refreshBookings();
            loadAvailableSeats();
        });

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(bottomButtonBar(refresh, cancel), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildAdminMoviesTab() {
        JPanel panel = standardContentPanel("Movie Management");

        adminMovieTableModel = new DefaultTableModel(new Object[]{"Movie ID", "Title", "Duration"}, 0);
        JTable table = styledTable(adminMovieTableModel);

        JTextField id = styledTextField();
        JTextField title = styledTextField();
        JTextField duration = styledTextField();
        JButton add = createAccentButton("Add Movie");
        JButton remove = createSecondaryButton("Remove Selected");

        JPanel form = new JPanel(new GridLayout(2, 4, 10, 10));
        form.setOpaque(false);
        form.add(labeled("Movie ID", id));
        form.add(labeled("Title", title));
        form.add(labeled("Duration", duration));
        form.add(add);
        form.add(new JPanel());
        form.add(new JPanel());
        form.add(new JPanel());
        form.add(remove);

        add.addActionListener(e -> {
            try {
                adminController.addMovie(id.getText().trim(), title.getText().trim(), Integer.parseInt(duration.getText().trim()));
                refreshAdminViews();
                info("Movie added.");
            } catch (Exception ex) {
                error("Unable to add movie.");
            }
        });

        remove.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                error("Select a movie row first.");
                return;
            }
            String movieId = String.valueOf(adminMovieTableModel.getValueAt(row, 0));
            adminController.removeMovie(movieId);
            refreshAdminViews();
        });

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildAdminShowsTab() {
        JPanel panel = standardContentPanel("Show Management");

        adminShowTableModel = new DefaultTableModel(new Object[]{"Show ID", "Movie", "Screen", "Start Time"}, 0);
        JTable table = styledTable(adminShowTableModel);

        adminMovieIdCombo = new JComboBox<>();
        adminScreenIdCombo = new JComboBox<>();
        styleCombo(adminMovieIdCombo);
        styleCombo(adminScreenIdCombo);

        JTextField showId = styledTextField();
        JTextField start = styledTextField();
        start.setText(LocalDateTime.now().plusHours(2).format(inputFormatter));
        JComboBox<String> pricing = new JComboBox<>(new String[]{"WEEKDAY", "WEEKEND"});
        styleCombo(pricing);

        JButton add = createAccentButton("Add Show");
        JButton remove = createSecondaryButton("Remove Selected");

        JPanel form = new JPanel(new GridLayout(2, 4, 10, 10));
        form.setOpaque(false);
        form.add(labeled("Show ID", showId));
        form.add(labeled("Movie ID", adminMovieIdCombo));
        form.add(labeled("Screen ID", adminScreenIdCombo));
        form.add(labeled("Start (yyyy-MM-ddTHH:mm)", start));
        form.add(labeled("Pricing", pricing));
        form.add(add);
        form.add(new JPanel());
        form.add(remove);

        add.addActionListener(e -> {
            try {
                LocalDateTime startTime = LocalDateTime.parse(start.getText().trim(), inputFormatter);
                if ("WEEKEND".equals(pricing.getSelectedItem())) {
                    adminController.addShow(showId.getText().trim(), String.valueOf(adminMovieIdCombo.getSelectedItem()), String.valueOf(adminScreenIdCombo.getSelectedItem()), startTime, new WeekendPricingStrategy());
                } else {
                    adminController.addShow(showId.getText().trim(), String.valueOf(adminMovieIdCombo.getSelectedItem()), String.valueOf(adminScreenIdCombo.getSelectedItem()), startTime, new WeekdayPricingStrategy());
                }
                refreshAdminViews();
                info("Show added.");
            } catch (Exception ex) {
                error("Unable to add show. Check fields.");
            }
        });

        remove.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                error("Select a show row first.");
                return;
            }
            String id = String.valueOf(adminShowTableModel.getValueAt(row, 0));
            adminController.removeShow(id);
            refreshAdminViews();
        });

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildAdminCustomersTab() {
        JPanel panel = standardContentPanel("Customer Controls");
        adminCustomerTableModel = new DefaultTableModel(new Object[]{"User ID", "Email", "Blocked"}, 0);
        JTable table = styledTable(adminCustomerTableModel);

        JButton block = createPrimaryButton("Block");
        JButton unblock = createSecondaryButton("Unblock");
        JButton refresh = createSecondaryButton("Refresh");

        block.addActionListener(e -> changeCustomerBlock(table, true));
        unblock.addActionListener(e -> changeCustomerBlock(table, false));
        refresh.addActionListener(e -> refreshAdminCustomers());

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(bottomButtonBar(block, unblock, refresh), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildHeader(String titleText) {
        RoundedPanel header = new RoundedPanel(new Color(255, 255, 255, 235), 16);
        header.setLayout(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JLabel title = new JLabel(titleText);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(new Color(23, 36, 66));

        JLabel userTag = new JLabel(loggedInUser == null ? "" : "Signed in: " + loggedInUser.getEmail());
        userTag.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        userTag.setForeground(new Color(80, 96, 126));

        header.add(title, BorderLayout.WEST);
        header.add(userTag, BorderLayout.EAST);
        return header;
    }

    private JButton createLogoutButton() {
        JButton logout = createSecondaryButton("Logout");
        logout.addActionListener(e -> {
            loggedInUser = null;
            appCards.show(appRoot, CARD_AUTH);
        });
        return logout;
    }

    private JPanel buildAuthCard(String title) {
        RoundedPanel panel = new RoundedPanel(new Color(243, 248, 255), 14);
        panel.setLayout(new GridBagLayout());
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 225, 241), 1),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)));

        JLabel t = new JLabel(title);
        t.setFont(new Font("Segoe UI", Font.BOLD, 18));
        t.setForeground(new Color(23, 52, 91));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = -1;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(4, 6, 14, 6);
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(t, gbc);
        return panel;
    }

    private JPanel standardContentPanel(String title) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JLabel header = new JLabel(title);
        header.setFont(new Font("Segoe UI", Font.BOLD, 19));
        header.setForeground(new Color(28, 48, 82));
        panel.add(header, BorderLayout.NORTH);
        return panel;
    }

    private JPanel bottomButtonBar(JButton... buttons) {
        JPanel bar = new JPanel(new GridLayout(1, buttons.length, 10, 10));
        bar.setOpaque(false);
        bar.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        for (JButton button : buttons) {
            bar.add(button);
        }
        return bar;
    }

    private JButton createNavButton(String text, ActionListener action) {
        JButton b = new JButton(text);
        b.addActionListener(action);
        b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setBackground(new Color(255, 255, 255, 30));
        b.setForeground(Color.WHITE);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 255, 255, 45), 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        return b;
    }

    private JButton createPrimaryButton(String text) {
        JButton b = new JButton(text);
        b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBackground(new Color(42, 96, 178));
        b.setForeground(Color.WHITE);
        b.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        return b;
    }

    private JButton createAccentButton(String text) {
        JButton b = createPrimaryButton(text);
        b.setBackground(new Color(27, 158, 119));
        return b;
    }

    private JButton createSecondaryButton(String text) {
        JButton b = new JButton(text);
        b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBackground(new Color(227, 236, 250));
        b.setForeground(new Color(24, 46, 82));
        b.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        return b;
    }

    private JTextField styledTextField() {
        JTextField field = new JTextField();
        field.setBackground(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 212, 232), 1),
                BorderFactory.createEmptyBorder(7, 8, 7, 8)));
        return field;
    }

    private JPasswordField styledPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setBackground(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 212, 232), 1),
                BorderFactory.createEmptyBorder(7, 8, 7, 8)));
        return field;
    }

    private void styleCombo(JComboBox<?> combo) {
        combo.setBackground(Color.WHITE);
        combo.setBorder(BorderFactory.createLineBorder(new Color(200, 212, 232), 1));
    }

    private JTable styledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.setGridColor(new Color(224, 232, 246));
        table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(213, 228, 255));
        table.setSelectionForeground(new Color(20, 38, 62));

        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(27, 67, 124));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        return table;
    }

    private JPanel labeled(String label, Component component) {
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        l.setForeground(new Color(70, 88, 118));
        panel.add(l, BorderLayout.NORTH);
        panel.add(component, BorderLayout.CENTER);
        return panel;
    }

    private GridBagConstraints centeredGbc() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1;
        gbc.weighty = 1;
        gbc.insets = new Insets(22, 22, 22, 22);
        gbc.anchor = GridBagConstraints.CENTER;
        return gbc;
    }

    private void addFormRow(JPanel panel, int y, String label, Component component) {
        GridBagConstraints labelGbc = new GridBagConstraints();
        labelGbc.gridx = 0;
        labelGbc.gridy = y;
        labelGbc.insets = new Insets(6, 6, 6, 8);
        labelGbc.anchor = GridBagConstraints.WEST;
        JLabel l = new JLabel(label);
        l.setForeground(new Color(66, 84, 113));
        panel.add(l, labelGbc);

        GridBagConstraints inputGbc = new GridBagConstraints();
        inputGbc.gridx = 1;
        inputGbc.gridy = y;
        inputGbc.fill = GridBagConstraints.HORIZONTAL;
        inputGbc.weightx = 1;
        inputGbc.insets = new Insets(6, 0, 6, 6);
        panel.add(component, inputGbc);
    }

    private void addButtonRow(JPanel panel, int y, JButton button) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = y;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(12, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(button, gbc);
    }

    private void loadAvailableSeats() {
        seatListModel.clear();
        Optional<Show> showOpt = selectedShow();
        if (showOpt.isEmpty()) {
            return;
        }
        for (Seat seat : bookingController.availableSeats(showOpt.get())) {
            seatListModel.addElement(seat);
        }
    }

    private void bookSelectedSeats() {
        Optional<Show> showOpt = selectedShow();
        if (showOpt.isEmpty()) {
            error("Select a show first.");
            return;
        }

        List<Seat> seats = seatList.getSelectedValuesList();
        if (seats.isEmpty()) {
            error("Select at least one seat.");
            return;
        }

        Optional<Booking> booking = bookingController.createBooking(
                loggedInUser,
                showOpt.get(),
                seats,
                cardField.getText().trim(),
                cvvField.getText().trim(),
                promoField.getText().trim());

        if (booking.isEmpty()) {
            error("Booking failed. Payment or seat lock failed.");
            return;
        }

        info("Booking confirmed: " + booking.get().getId() + " | Amount: " + booking.get().getTotalAmount());
        refreshBookings();
        loadAvailableSeats();
    }

    private Optional<Show> selectedShow() {
        String selection = (String) showSelector.getSelectedItem();
        if (selection == null || selection.isBlank()) {
            return Optional.empty();
        }
        String showId = selection.split(" ")[0];
        return movieController.getShow(showId);
    }

    private void changeCustomerBlock(JTable table, boolean block) {
        int row = table.getSelectedRow();
        if (row < 0) {
            error("Select a customer row first.");
            return;
        }
        String email = String.valueOf(adminCustomerTableModel.getValueAt(row, 1));
        if (block) {
            adminController.blockCustomer(email);
        } else {
            adminController.unblockCustomer(email);
        }
        refreshAdminCustomers();
    }

    private void refreshCustomerViews() {
        refreshMovies();
        refreshShowSelector();
        refreshBookings();
        loadAvailableSeats();
    }

    private void refreshMovies() {
        movieTableModel.setRowCount(0);
        for (Movie movie : movieController.browseMovies()) {
            movieTableModel.addRow(new Object[]{movie.getId(), movie.getTitle(), movie.getDurationInMinutes()});
        }
    }

    private void refreshShowSelector() {
        List<String> items = new ArrayList<>();
        for (Show show : movieController.browseShows()) {
            Cinema cinema = service.findCinemaForShow(show);
            String city = cinema == null ? "-" : cinema.getCity().getName();
            items.add(show.getId() + " | " + show.getMovie().getTitle() + " | " + city + " | " + show.getStartTime().format(showFormatter));
        }
        showSelector.setModel(new DefaultComboBoxModel<>(items.toArray(new String[0])));
    }

    private void refreshBookings() {
        bookingTableModel.setRowCount(0);
        for (Booking booking : bookingController.userBookings(loggedInUser)) {
            String seats = booking.getSeats().stream().map(Seat::getId).reduce((a, b) -> a + "," + b).orElse("");
            bookingTableModel.addRow(new Object[]{booking.getId(), booking.getShow().getMovie().getTitle(), seats, booking.getTotalAmount(), booking.getState()});
        }
    }

    private void refreshAdminViews() {
        refreshAdminMovies();
        refreshAdminShows();
        refreshAdminCustomers();
        refreshAdminShowFormCombos();
    }

    private void refreshAdminMovies() {
        adminMovieTableModel.setRowCount(0);
        for (Movie movie : movieController.browseMovies()) {
            adminMovieTableModel.addRow(new Object[]{movie.getId(), movie.getTitle(), movie.getDurationInMinutes()});
        }
    }

    private void refreshAdminShows() {
        adminShowTableModel.setRowCount(0);
        for (Show show : movieController.browseShows()) {
            adminShowTableModel.addRow(new Object[]{show.getId(), show.getMovie().getTitle(), show.getScreen().getId(), show.getStartTime().format(showFormatter)});
        }
    }

    private void refreshAdminCustomers() {
        adminCustomerTableModel.setRowCount(0);
        for (User customer : adminController.customers()) {
            adminCustomerTableModel.addRow(new Object[]{customer.getId(), customer.getEmail(), customer.isBlocked()});
        }
    }

    private void refreshAdminShowFormCombos() {
        List<String> movieIds = movieController.browseMovies().stream().map(Movie::getId).toList();
        List<String> screenIds = new ArrayList<>();
        for (Cinema cinema : service.getAllCinemas()) {
            for (Screen screen : cinema.getScreens()) {
                screenIds.add(screen.getId());
            }
        }
        adminMovieIdCombo.setModel(new DefaultComboBoxModel<>(movieIds.toArray(new String[0])));
        adminScreenIdCombo.setModel(new DefaultComboBoxModel<>(screenIds.toArray(new String[0])));
    }

    private void info(String message) {
        JOptionPane.showMessageDialog(frame, message, "Info", JOptionPane.INFORMATION_MESSAGE);
    }

    private void error(String message) {
        JOptionPane.showMessageDialog(frame, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void seedDataIfNeeded() {
        if (!movieController.browseMovies().isEmpty()) {
            return;
        }

        service.createAdmin("System Admin", "admin@movie.com", "admin123");
        service.addCity("CITY-1", "Bangalore");

        Screen screen1 = DemoSeedFactory.createScreen("SCR-1", "S");
        Screen screen2 = DemoSeedFactory.createScreen("SCR-2", "S2");
        service.addCinema("CIN-1", "PVR Orion", "CITY-1", List.of(screen1, screen2));

        adminController.addMovie("MOV-1", "Inception", 148);
        adminController.addMovie("MOV-2", "Interstellar", 169);
        adminController.addShow("SHOW-1", "MOV-1", "SCR-1", LocalDateTime.now().plusHours(2), new WeekdayPricingStrategy());
        adminController.addShow("SHOW-2", "MOV-2", "SCR-2", LocalDateTime.now().plusHours(5), new WeekendPricingStrategy());
    }

    public static void startOnEdt() {
        SwingUtilities.invokeLater(() -> new SwingView().launch());
    }

    private static class GradientPanel extends JPanel {
        private final Color start;
        private final Color end;

        GradientPanel(Color start, Color end) {
            this.start = start;
            this.end = end;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setPaint(new GradientPaint(0, 0, start, getWidth(), getHeight(), end));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class RoundedPanel extends JPanel {
        private final Color bg;
        private final int arc;

        RoundedPanel(Color bg, int arc) {
            this.bg = bg;
            this.arc = arc;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
