/*
yakuimaido
Person GUI Final Project
*/

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import javax.swing.border.LineBorder;
import javax.swing.filechooser.FileNameExtensionFilter;

public class PersonGUI extends JFrame {

    private static final Color PINK = new Color(255, 225, 239);
    private static final Color PURPLE = new Color(229, 213, 249);
    private static final Color BACKGROUND = new Color(255, 245, 251);
    private static final Color TEXT = new Color(84, 57, 105);
    private static final Color WHITE = new Color(255, 253, 255);

    private ArrayList<Person> people = new ArrayList<Person>();
    private JComboBox<Person> personList = new JComboBox<Person>();
    private JComboBox<String> personType = new JComboBox<String>(new String[] {
        "Person", "RegisteredPerson", "StudentPerson"
    });
    private JTextField firstName = new JTextField();
    private JTextField lastName = new JTextField();
    private JTextField birthDate = new JTextField();
    private JTextField governmentID = new JTextField();
    private JTextField studentID = new JTextField();
    private JLabel status = new JLabel("Untitled | 0 people");
    private JMenuItem saveItem;
    private JMenuItem saveAsItem;
    private JButton newPersonButton = new JButton("Add Person");
    private JButton copyButton = new JButton("Create From Selected");
    private JButton finishButton = new JButton("Finish Person");
    private JButton cancelButton = new JButton("Cancel");
    private JButton deleteButton = new JButton("Delete Selected");
    private File currentFile;
    private boolean changed = false;
    private boolean updating = false;
    private boolean constructing = false;
    private Person basedOn;

    public PersonGUI() {
        setTitle("Person Application");
        setSize(740, 440);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent e) {
                exitProgram();
            }
        });

        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        fileMenu.setForeground(TEXT);
        addMenuItem(fileMenu, "New", new Runnable() {
            public void run() { newFile(); }
        });
        addMenuItem(fileMenu, "Open...", new Runnable() {
            public void run() { openFile(); }
        });
        saveItem = addMenuItem(fileMenu, "Save", new Runnable() {
            public void run() { saveFile(); }
        });
        saveAsItem = addMenuItem(fileMenu, "Save As...", new Runnable() {
            public void run() { saveAsFile(); }
        });
        fileMenu.addSeparator();
        addMenuItem(fileMenu, "Exit", new Runnable() {
            public void run() { exitProgram(); }
        });
        menuBar.add(fileMenu);

        JMenu helpMenu = new JMenu("Help");
        helpMenu.setForeground(TEXT);
        addMenuItem(helpMenu, "How to Use", new Runnable() {
            public void run() {
                JOptionPane.showMessageDialog(PersonGUI.this,
                    "Click Add Person to begin a new entry.\n" +
                    "Click Create From Selected to make a new Person or subtype from an existing one.\n" +
                    "Birth date and ID fields are optional. Click Finish Person when ready.\n" +
                    "Save and Save As are disabled until you finish or cancel an entry.\n" +
                    "Select a person to delete them. Use File > Open and Save to load and store lists.",
                    "Help", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        menuBar.add(helpMenu);
        setJMenuBar(menuBar);

        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.add(new JLabel("Select Person:"), BorderLayout.WEST);
        top.add(personList, BorderLayout.CENTER);

        JPanel fields = new JPanel(new GridLayout(6, 2, 8, 8));
        fields.add(new JLabel("Person Type:"));
        fields.add(personType);
        fields.add(new JLabel("First Name:"));
        fields.add(firstName);
        fields.add(new JLabel("Last Name:"));
        fields.add(lastName);
        fields.add(new JLabel("Birth Date (M/D/YYYY):"));
        fields.add(birthDate);
        fields.add(new JLabel("Government ID:"));
        fields.add(governmentID);
        fields.add(new JLabel("Student ID:"));
        fields.add(studentID);

        JPanel buttons = new JPanel();
        buttons.add(newPersonButton);
        buttons.add(copyButton);
        buttons.add(finishButton);
        buttons.add(cancelButton);
        buttons.add(deleteButton);

        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.add(fields, BorderLayout.CENTER);
        center.add(buttons, BorderLayout.SOUTH);
        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        content.add(top, BorderLayout.NORTH);
        content.add(center, BorderLayout.CENTER);
        content.add(status, BorderLayout.SOUTH);
        setContentPane(content);

        personList.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { showPerson(); }
        });
        personType.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { setFieldsEnabled(); }
        });
        newPersonButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { beginPerson(null); }
        });
        copyButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                Person selected = (Person) personList.getSelectedItem();
                if (selected != null) beginPerson(selected);
            }
        });
        finishButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { finishPerson(); }
        });
        cancelButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { cancelPerson(); }
        });
        deleteButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { deletePerson(); }
        });

        applyPastelTheme(content, top, fields, buttons, menuBar);
        refreshList(-1);
    }

    private void applyPastelTheme(JPanel content, JPanel top, JPanel fields,
                                  JPanel buttons, JMenuBar menuBar) {
        content.setBackground(BACKGROUND);
        top.setBackground(BACKGROUND);
        fields.setBackground(BACKGROUND);
        buttons.setBackground(BACKGROUND);
        menuBar.setBackground(PURPLE);
        status.setForeground(TEXT);
        status.setFont(new Font("Dialog", Font.PLAIN, 12));

        for (java.awt.Component component : fields.getComponents()) {
            if (component instanceof JLabel) {
                component.setForeground(TEXT);
                component.setFont(new Font("Dialog", Font.BOLD, 13));
            }
        }
        for (java.awt.Component component : top.getComponents()) {
            if (component instanceof JLabel) {
                component.setForeground(TEXT);
                component.setFont(new Font("Dialog", Font.BOLD, 13));
            }
        }
        JTextField[] textFields = { firstName, lastName, birthDate, governmentID, studentID };
        for (JTextField field : textFields) {
            field.setBackground(WHITE);
            field.setForeground(TEXT);
            field.setCaretColor(TEXT);
            field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(PURPLE, 1, true),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        }
        JComboBox<?>[] lists = { personList, personType };
        for (JComboBox<?> list : lists) {
            list.setBackground(WHITE);
            list.setForeground(TEXT);
            list.setFont(new Font("Dialog", Font.PLAIN, 13));
        }
        JButton[] allButtons = { newPersonButton, copyButton, finishButton, cancelButton, deleteButton };
        for (int i = 0; i < allButtons.length; i++) {
            JButton button = allButtons[i];
            button.setBackground(i == 2 ? PURPLE : PINK);
            button.setForeground(TEXT);
            button.setFocusPainted(false);
            button.setOpaque(true);
            button.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(PURPLE, 1, true),
                BorderFactory.createEmptyBorder(7, 12, 7, 12)));
        }
    }

    private JMenuItem addMenuItem(JMenu menu, String title, final Runnable action) {
        JMenuItem item = new JMenuItem(title);
        item.setBackground(BACKGROUND);
        item.setForeground(TEXT);
        item.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { action.run(); }
        });
        menu.add(item);
        return item;
    }

    private void setFieldsEnabled() {
        int type = personType.getSelectedIndex();
        personType.setEnabled(constructing);
        firstName.setEnabled(constructing);
        lastName.setEnabled(constructing);
        birthDate.setEnabled(constructing);
        governmentID.setEnabled(constructing && type >= 1);
        studentID.setEnabled(constructing && type == 2);
        saveItem.setEnabled(!constructing);
        saveAsItem.setEnabled(!constructing);
        newPersonButton.setEnabled(!constructing);
        copyButton.setEnabled(!constructing && personList.getSelectedIndex() >= 0);
        finishButton.setEnabled(constructing);
        cancelButton.setEnabled(constructing);
        deleteButton.setEnabled(!constructing && personList.getSelectedIndex() >= 0);
        personList.setEnabled(!constructing);
    }

    private void clearFields() {
        updating = true;
        personType.setSelectedIndex(0);
        firstName.setText("");
        lastName.setText("");
        birthDate.setText("");
        governmentID.setText("");
        studentID.setText("");
        updating = false;
        setFieldsEnabled();
    }

    private void showPerson() {
        if (updating || constructing) return;
        Person p = (Person) personList.getSelectedItem();
        if (p == null) {
            clearFields();
            return;
        }
        updating = true;
        firstName.setText(p.getFirstName());
        lastName.setText(p.getLastName());
        birthDate.setText(p.getBirthDate() == null ? "" : dateForField(p.getBirthDate()));
        governmentID.setText("");
        studentID.setText("");
        if (p instanceof StudentPerson) {
            personType.setSelectedIndex(2);
            governmentID.setText(((StudentPerson) p).getGovernmentID());
            studentID.setText(((StudentPerson) p).getStudentID());
        } else if (p instanceof RegisteredPerson) {
            personType.setSelectedIndex(1);
            governmentID.setText(((RegisteredPerson) p).getGovernmentID());
        } else {
            personType.setSelectedIndex(0);
        }
        updating = false;
        setFieldsEnabled();
    }

    private void beginPerson(Person existing) {
        if (constructing) return;
        basedOn = existing;
        constructing = true;
        clearFields();
        if (existing != null) {
            firstName.setText(existing.getFirstName());
            lastName.setText(existing.getLastName());
            if (existing.getBirthDate() != null)
                birthDate.setText(dateForField(existing.getBirthDate()));
            if (existing instanceof RegisteredPerson) {
                governmentID.setText(((RegisteredPerson) existing).getGovernmentID());
            }
            if (existing instanceof StudentPerson) {
                studentID.setText(((StudentPerson) existing).getStudentID());
            }
            if (existing instanceof StudentPerson) personType.setSelectedIndex(2);
            else if (existing instanceof RegisteredPerson) personType.setSelectedIndex(2);
            else personType.setSelectedIndex(1);
        }
        setFieldsEnabled();
        updateStatus();
        firstName.requestFocusInWindow();
    }

    private String dateForField(PersonDate date) {
        return date.getMonthNumber() + "/" + date.getDayofMonth() + "/" + date.getYear();
    }

    private PersonDate readDate() {
        String value = birthDate.getText().trim();
        if (value.length() == 0) return null;
        try {
            String[] parts = value.split("/");
            if (parts.length != 3) throw new InvalidDateException("Invalid date");
            int month = Integer.parseInt(parts[0].trim());
            int day = Integer.parseInt(parts[1].trim());
            int year = Integer.parseInt(parts[2].trim());
            if (year < 1 || year > 9999)
                throw new InvalidDateException("Invalid year");
            PersonDate date = new PersonDate(day, month, year);
            date.setDayName(PersonDate.HIDE_DAY_NAME);
            return date;
        } catch (InvalidDateException e) {
            JOptionPane.showMessageDialog(this, "Invalid Date!", "Invalid Date!",
                JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid Date!", "Invalid Date!",
                JOptionPane.ERROR_MESSAGE);
        }
        birthDate.setText("");
        birthDate.requestFocusInWindow();
        return null;
    }

    private Person makePerson() {
        String first = firstName.getText().trim();
        String last = lastName.getText().trim();
        String government = governmentID.getText().trim();
        String student = studentID.getText().trim();
        if (first.length() == 0 || last.length() == 0) {
            JOptionPane.showMessageDialog(this, "Enter a first and last name.");
            return null;
        }
        boolean hasDate = birthDate.getText().trim().length() > 0;
        PersonDate date = readDate();
        if (hasDate && date == null) return null;
        int type = personType.getSelectedIndex();
        boolean sameNames = basedOn != null && first.equals(basedOn.getFirstName())
            && last.equals(basedOn.getLastName());
        if (type == 0) return new Person(first, last, date);
        if (type == 1) {
            if (sameNames) return new RegisteredPerson(basedOn, government, date);
            return new RegisteredPerson(first, last, date, government);
        }
        if (sameNames) {
            RegisteredPerson registered;
            if (basedOn instanceof RegisteredPerson &&
                government.equals(((RegisteredPerson) basedOn).getGovernmentID())) {
                registered = (RegisteredPerson) basedOn;
            } else {
                registered = new RegisteredPerson(basedOn, government, date);
            }
            return new StudentPerson(registered, student, date);
        }
        return new StudentPerson(first, last, date, government, student);
    }

    private void finishPerson() {
        if (!constructing) return;
        Person p = makePerson();
        if (p == null) return;
        people.add(p);
        basedOn = null;
        constructing = false;
        changed = true;
        refreshList(people.size() - 1);
    }

    private void cancelPerson() {
        if (!constructing) return;
        basedOn = null;
        constructing = false;
        refreshList(personList.getSelectedIndex());
    }

    private void deletePerson() {
        if (constructing) return;
        int index = personList.getSelectedIndex();
        if (index < 0) return;
        int answer = JOptionPane.showConfirmDialog(this,
            "Delete " + people.get(index).getFirstName() + " " + people.get(index).getLastName() + "?",
            "Delete Person", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) return;
        people.remove(index);
        changed = true;
        refreshList(people.isEmpty() ? -1 : Math.min(index, people.size() - 1));
    }

    private void refreshList(int selected) {
        updating = true;
        personList.removeAllItems();
        for (Person p : people) personList.addItem(p);
        personList.setSelectedIndex(selected);
        updating = false;
        if (selected >= 0) showPerson();
        else clearFields();
        setFieldsEnabled();
        updateStatus();
    }

    private void updateStatus() {
        String name = currentFile == null ? "Untitled" : currentFile.getName();
        status.setText(name + (changed ? " *" : "") + "  |  " + people.size() + " people" +
            (constructing ? "  |  Creating Person (finish or cancel before saving)" : ""));
        setTitle("Person Application - " + name + (changed ? " *" : ""));
    }

    private boolean confirmConstruction() {
        if (!constructing) return true;
        int answer = JOptionPane.showConfirmDialog(this,
            "Discard the unfinished Person?", "Unfinished Person", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) return false;
        cancelPerson();
        return true;
    }

    private boolean confirmChanges() {
        if (!changed) return true;
        int answer = JOptionPane.showConfirmDialog(this,
            "Save first?", "Unsaved Changes", JOptionPane.YES_NO_CANCEL_OPTION);
        if (answer == JOptionPane.CANCEL_OPTION || answer == JOptionPane.CLOSED_OPTION) return false;
        if (answer == JOptionPane.YES_OPTION) return saveFile();
        return true;
    }

    private void newFile() {
        if (!confirmConstruction() || !confirmChanges()) return;
        people = new ArrayList<Person>();
        currentFile = null;
        changed = false;
        refreshList(-1);
    }

    private JFileChooser makeChooser() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Person files (*.dat)", "dat"));
        if (currentFile != null) chooser.setSelectedFile(currentFile);
        return chooser;
    }

    private void openFile() {
        if (!confirmConstruction() || !confirmChanges()) return;
        JFileChooser chooser = makeChooser();
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File file = chooser.getSelectedFile();
        try (ObjectInputStream input = new ObjectInputStream(new FileInputStream(file))) {
            Object saved = input.readObject();
            if (!(saved instanceof ArrayList<?>)) throw new Exception("Not a Person file.");
            ArrayList<?> list = (ArrayList<?>) saved;
            ArrayList<Person> loaded = new ArrayList<Person>();
            for (Object item : list) {
                if (!(item instanceof Person)) throw new Exception("File contains invalid objects.");
                loaded.add((Person) item);
            }
            people = loaded;
            currentFile = file;
            changed = false;
            refreshList(people.isEmpty() ? -1 : 0);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Could not open file:\n" + e.getMessage(),
                "Open Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean saveFile() {
        if (constructing) return false;
        if (currentFile == null) return saveAsFile();
        try (ObjectOutputStream output = new ObjectOutputStream(new FileOutputStream(currentFile))) {
            output.writeObject(people);
            changed = false;
            updateStatus();
            return true;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Could not save file:\n" + e.getMessage(),
                "Save Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private boolean saveAsFile() {
        if (constructing) return false;
        JFileChooser chooser = makeChooser();
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return false;
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".dat")) {
            file = new File(file.getParentFile(), file.getName() + ".dat");
        }
        if (file.exists()) {
            int answer = JOptionPane.showConfirmDialog(this, "Overwrite existing file?",
                "Confirm Save", JOptionPane.YES_NO_OPTION);
            if (answer != JOptionPane.YES_OPTION) return false;
        }
        File oldFile = currentFile;
        currentFile = file;
        if (!saveFile()) {
            currentFile = oldFile;
            updateStatus();
            return false;
        }
        return true;
    }

    private void exitProgram() {
        if (!confirmConstruction()) return;
        if (confirmChanges()) dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new PersonGUI().setVisible(true);
            }
        });
    }
}
