import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

public class PersonGUIApp extends JFrame {
    private DefaultListModel<Person> personListModel;
    private JList<Person> personList;

    private JMenuItem miNew;
    private JMenuItem miOpen;
    private JMenuItem miSave;
    private JMenuItem miSaveAs;
    private JMenuItem miExit;

    private JMenuItem miHelpAbout;

    private File currentFile = null;
    private boolean dirty = false;

    public PersonGUIApp() {
        super("Person GUI");
        initComponents();
        initMenu();
        initWindowListener();
        setSize(600, 400);
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        personListModel = new DefaultListModel<>();
        personList = new JList<>(personListModel);
        personList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(personList);

        JButton addButton = new JButton("Add Person");
        JButton deleteButton = new JButton("Delete Selected");
        JButton cloneButton = new JButton("New From Selected");

        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onAddPerson();
            }
        });

        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onDeletePerson();
            }
        });

        cloneButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onClonePerson();
            }
        });

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(cloneButton);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(scrollPane, BorderLayout.CENTER);
        getContentPane().add(buttonPanel, BorderLayout.SOUTH);
    }

    private void initMenu() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        miNew = new JMenuItem("New");
        miOpen = new JMenuItem("Open...");
        miSave = new JMenuItem("Save");
        miSaveAs = new JMenuItem("Save As...");
        miExit = new JMenuItem("Exit");

        miSave.setEnabled(false);
        miSaveAs.setEnabled(false);

        miNew.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onNewFile();
            }
        });

        miOpen.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onOpenFile();
            }
        });

        miSave.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onSave();
            }
        });

        miSaveAs.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onSaveAs();
            }
        });

        miExit.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onExit();
            }
        });

        fileMenu.add(miNew);
        fileMenu.add(miOpen);
        fileMenu.addSeparator();
        fileMenu.add(miSave);
        fileMenu.add(miSaveAs);
        fileMenu.addSeparator();
        fileMenu.add(miExit);

        JMenu helpMenu = new JMenu("Help");
        miHelpAbout = new JMenuItem("About / Help");
        miHelpAbout.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onHelp();
            }
        });
        helpMenu.add(miHelpAbout);

        menuBar.add(fileMenu);
        menuBar.add(helpMenu);

        setJMenuBar(menuBar);
    }

    private void initWindowListener() {
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (checkSaveBeforeLosingChanges("exit")) {
                    dispose();
                }
            }
        });
    }

    private void onNewFile() {
        if (!checkSaveBeforeLosingChanges("create a new file")) {
            return;
        }
        personListModel.clear();
        currentFile = null;
        dirty = false;
        updateTitle();
        miSave.setEnabled(false);
        miSaveAs.setEnabled(false);
    }

    private void onOpenFile() {
        if (!checkSaveBeforeLosingChanges("open a file")) {
            return;
        }
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File f = chooser.getSelectedFile();
            loadFromFile(f);
        }
    }

    private void onSave() {
        if (currentFile == null) {
            onSaveAs();
        } else {
            saveToFile(currentFile);
        }
    }

    private void onSaveAs() {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File f = chooser.getSelectedFile();
            saveToFile(f);
        }
    }

    private void onExit() {
        if (checkSaveBeforeLosingChanges("exit")) {
            dispose();
        }
    }

    private void onHelp() {
        JOptionPane.showMessageDialog(this,
                "Person GUI\n\n" +
                        "File -> New: start a new list.\n" +
                        "File -> Open: load a list from file.\n" +
                        "Add Person: create Person / RegisteredPerson / OCCCPerson.\n" +
                        "New From Selected: create a new Person based on selected.\n" +
                        "Delete Selected: remove the selected entry.\n" +
                        "Save / Save As: save using Java serialization.\n",
                "Help", JOptionPane.INFORMATION_MESSAGE);
    }

    private void onAddPerson() {
        setSaveEnabled(false); // disable Save / Save As while dialog open
        PersonDialog dialog = new PersonDialog(this);
        dialog.setVisible(true);
        Person p = dialog.getResultPerson();
        setSaveEnabled(true); // re-enable after dialog

        if (p != null) {
            personListModel.addElement(p);
            markDirty();
        }
    }

    private void onClonePerson() {
        int index = personList.getSelectedIndex();
        if (index < 0) {
            JOptionPane.showMessageDialog(this,
                    "No person selected.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Person original = personListModel.get(index);
        setSaveEnabled(false);
        PersonDialog dialog = new PersonDialog(this, original);
        dialog.setVisible(true);
        Person p = dialog.getResultPerson();
        setSaveEnabled(true);

        if (p != null) {
            personListModel.addElement(p);
            markDirty();
        }
    }

    private void onDeletePerson() {
        int index = personList.getSelectedIndex();
        if (index >= 0) {
            personListModel.remove(index);
            markDirty();
        } else {
            JOptionPane.showMessageDialog(this,
                    "No person selected.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void setSaveEnabled(boolean enabled) {
        miSave.setEnabled(enabled && (currentFile != null || personListModel.size() > 0));
        miSaveAs.setEnabled(enabled && personListModel.size() > 0);
    }

    private void markDirty() {
        dirty = true;
        if (personListModel.size() > 0) {
            miSave.setEnabled(currentFile != null);
            miSaveAs.setEnabled(true);
        }
        updateTitle();
    }

    private void updateTitle() {
        String title = "Person GUI";
        if (currentFile != null) {
            title += " - " + currentFile.getName();
        }
        if (dirty) {
            title += " *";
        }
        setTitle(title);
    }

    private boolean checkSaveBeforeLosingChanges(String action) {
        if (!dirty) {
            return true;
        }

        int option = JOptionPane.showConfirmDialog(
                this,
                "Save before " + action + "?",
                "Unsaved Changes",
                JOptionPane.YES_NO_CANCEL_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (option == JOptionPane.CANCEL_OPTION || option == JOptionPane.CLOSED_OPTION) {
            return false;
        } else if (option == JOptionPane.NO_OPTION) {
            return true;
        } else { // YES
            onSave();
            return !dirty; // if save succeeded, dirty should now be false
        }
    }

    private void saveToFile(File f) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(f))) {
            List<Person> list = new ArrayList<>();
            Enumeration<Person> e = personListModel.elements();
            while (e.hasMoreElements()) {
                list.add(e.nextElement());
            }
            oos.writeObject(list);
            currentFile = f;
            dirty = false;
            updateTitle();
            miSave.setEnabled(true);
            miSaveAs.setEnabled(true);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error saving file: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @SuppressWarnings("unchecked")
    private void loadFromFile(File f) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            Object obj = ois.readObject();
            if (obj instanceof List) {
                personListModel.clear();
                for (Person p : (List<Person>) obj) {
                    personListModel.addElement(p);
                }
                currentFile = f;
                dirty = false;
                updateTitle();
                miSave.setEnabled(true);
                miSaveAs.setEnabled(personListModel.size() > 0);
            } else {
                JOptionPane.showMessageDialog(this,
                        "File format not recognized.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error loading file: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                PersonGUIApp app = new PersonGUIApp();
                app.setVisible(true);
            }
        });
    }
}
