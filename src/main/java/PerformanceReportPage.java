import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;

import javax.swing.*;

import java.util.List;

import javax.imageio.ImageIO;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class PerformanceReportPage extends JFrame{
    private User user;
    private String savedFolderPath;
    private String chosenDocumentLogoPath;
    private String savedEmailFormat;
    private JTextField programTextField;
    private JTextField yearStudyTextField;
    private JLabel statusResult;
    private JRadioButton semesterRadioButton;
    private JLabel chosenDocumentLogoLabel;

    // debounce timer so we don't check on every keystroke
    private Timer statusDebounceTimer;

    public PerformanceReportPage(User user)
    {
        this.user = user;
        
        //JFRAME Configuration
        setSize(1000,600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 20));
        createHeaderAndBody(mainPanel);
        add(mainPanel);
    }

    private void exportToPdf(List <Student> studentInfoList){
        //check in case the document has been generated
        if (this.statusResult.getText().equals("Available")) {
            if (!(createConfirmDiaglog("The documents have been generated. Do you want to overwrite all documents with the new generated ones?"))){return;}
        }

        //check in case logoPath is not found
        String defaultLogoPath = ResourceManager.getDefultLogoDataPath();
        if (!(chosenDocumentLogoPath.equalsIgnoreCase(defaultLogoPath))) {
            File file = new File(chosenDocumentLogoPath);
            //if not found, use default logo
            if (!(file.exists())){
                if (!(createConfirmDiaglog("The selected logo file was not found. Do you want to continue with the default logo?"))){return;}
                this.chosenDocumentLogoPath = defaultLogoPath;
                this.chosenDocumentLogoLabel.setText("defaultLogo.png");
            }
        }

        //get filter, yearStudy, program, folderPath
        String filter = checkSemYearStatus();
        String yearStudy = yearStudyTextField.getText().toLowerCase();
        String program = programTextField.getText().toLowerCase();
        String folderPath = Paths.get(savedFolderPath, "Academic Performance Reports", yearStudy, program, filter).toString();

        //create performance report
        try {
            PdfFile pdfFile = new StudentPerformanceReport(filter);
            DocumentService performanceReport = new DocumentService(pdfFile, true);
            if (performanceReport.generateManyPerformanceReports(chosenDocumentLogoPath,yearStudy, program, folderPath)){
                JOptionPane.showMessageDialog(null, "The document has been successfuly generated!", "Information", JOptionPane.INFORMATION_MESSAGE);
                updateStatus(); 
            }else{
                JOptionPane.showMessageDialog(null, "The following filter doesn't match to any students, please try again!", "Information", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception e) {
            //if error, delete the new created folder
            File directory = new File(folderPath);
            directory.delete();
            JOptionPane.showMessageDialog(null, e, "Error message", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void updateStatusAsync() {
        String filter = checkSemYearStatus();
        String program = programTextField.getText().toLowerCase();
        String yearStudy = yearStudyTextField.getText().toLowerCase();

        //if there are no inputs
        if(program.equals("") || yearStudy.equals("")){
            return;
        }

        String folderPath = Paths.get(savedFolderPath, "Academic Performance Reports", yearStudy, program, filter).toString();

        new SwingWorker<Boolean, Void>() {
            protected  Boolean doInBackground() {
                File folder = new File(folderPath);
                return folder.exists() && folder.isDirectory();
            }
            protected void done() {
                boolean available = false;
                try { available = get(); } catch (Exception ignored) {}
                statusResult.setText(available ? "Available" : "Not Available");
                statusResult.setForeground(available ? Color.GREEN : Color.RED);
            }
        }.execute();
    }

    private void checkProgram(){
        // create a one-shot timer (300ms) that will trigger the async check
        if (statusDebounceTimer == null) {
            statusDebounceTimer = new Timer(300, ae -> updateStatusAsync());
            statusDebounceTimer.setRepeats(false);
        }

        programTextField.getDocument().addDocumentListener(new DocumentListener() {
            private void restartTimer() {
                if (statusDebounceTimer.isRunning()) {
                    statusDebounceTimer.restart();
                } else {
                    statusDebounceTimer.start();
                }
            }
            public void insertUpdate(DocumentEvent e) { restartTimer(); }
            public void removeUpdate(DocumentEvent e) { restartTimer(); }
            public void changedUpdate(DocumentEvent e) { restartTimer(); }
        });
    }

    private void checkYearStudy(){
        if (statusDebounceTimer == null) {
            statusDebounceTimer = new Timer(300, ae -> updateStatusAsync());
            statusDebounceTimer.setRepeats(false);
        }

        yearStudyTextField.getDocument().addDocumentListener(new DocumentListener() {
            private void restartTimer() {
                if (statusDebounceTimer.isRunning()) {
                    statusDebounceTimer.restart();
                } else {
                    statusDebounceTimer.start();
                }
            }
            public void insertUpdate(DocumentEvent e) { restartTimer(); }
            public void removeUpdate(DocumentEvent e) { restartTimer(); }
            public void changedUpdate(DocumentEvent e) { restartTimer(); }
        });
    }


    private void browseFolderPath(JLabel folderPathLabel){
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);

        //open a window to choose file
        int option = chooser.showOpenDialog(this);

        //if folder is selected
        if (option == JFileChooser.APPROVE_OPTION) {
            File selectedFolder = chooser.getSelectedFile();
            folderPathLabel.setText(selectedFolder.getAbsolutePath());
            this.savedFolderPath = selectedFolder.getAbsolutePath();
            updateStatus();
        }
    }

    private boolean browseLogoPath(){
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);

        //open a window to choose file
        int option = chooser.showOpenDialog(this);

        //if logo is selected
        if (option == JFileChooser.APPROVE_OPTION){
            File selectedFile = chooser.getSelectedFile();
            try{
                //check if the image can be opened
                BufferedImage chosenImage = ImageIO.read(selectedFile);
                this.chosenDocumentLogoPath = selectedFile.getAbsolutePath();
                this.chosenDocumentLogoLabel.setText(selectedFile.getName());

                return chosenImage != null;
            }catch(IOException e){
                //errors means cannot be opened
                System.out.println(e);
                return false;
            }
        }else{
            return false;
        }
    }
    private void resetSettings(JLabel folderPathLabel,JLabel chosenDocumentLogoLabel,JLabel emailFormatLabel){
        //set labels to its default content
        folderPathLabel.setText("D:\\");
        chosenDocumentLogoLabel.setText("defaultLogo.png");
        emailFormatLabel.setText("Default Email Description");

        //set fields to its default content, following the content's labels
        this.savedFolderPath = "D:\\";
        this.chosenDocumentLogoPath = ResourceManager.getDefultLogoDataPath();
        this.savedEmailFormat = "Default Email Description";
    }

    private void goBack(){
        this.dispose();
        String role = user.getRole();

        if (role.equals("Admin")) {
            new CourseAdminPage(user).setVisible(true);
        } else if (role.equals("AcademicOfficer")) {
            new AcademicOfficerPage(user).setVisible(true);
        }
    }

    private String checkSemYearStatus(){
        String filter;

        //by default semester is always true
        if(semesterRadioButton.isSelected()){
            filter = "semester";
        }else{
            filter = "year";
        }

        return filter;
    }

    private void updateStatus(){        
        String folderPath = Paths.get(
            savedFolderPath, 
            "Academic Performance Reports", 
            yearStudyTextField.getText().toLowerCase(), 
            programTextField.getText().toLowerCase(), 
            checkSemYearStatus()
            ).toString();

        File folder = new File(folderPath);

        //check if local device has the folder
        if(folder.exists() && folder.isDirectory()){
            //has the folder = has the document file
            statusResult.setText("Available");
            statusResult.setForeground(Color.GREEN);
        }else{
            //doens't have the folder = doesn't have the document file
            statusResult.setText("Not Available");
            statusResult.setForeground(Color.RED);
        }
    }

    private boolean createConfirmDiaglog(String message){
        int result = JOptionPane.showConfirmDialog(null,message,"Confirmation",JOptionPane.YES_NO_OPTION);
        return result == JOptionPane.YES_OPTION;
    }

    private JPanel createElementForEmail(){
        JPanel emailPanel = new JPanel();
        emailPanel.setLayout(new BoxLayout(emailPanel, BoxLayout.Y_AXIS));
        emailPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        emailPanel.setPreferredSize(new Dimension(Integer.MAX_VALUE, 250));

        JLabel emailDescriptionLabel = new JLabel("Email Description: ");
        emailDescriptionLabel.setFont(new Font("Serif", Font.BOLD, 25));
        emailDescriptionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea emailDescriptionTextArea = new JTextArea(8, 1);
        emailDescriptionTextArea.setLineWrap(true);
        emailDescriptionTextArea.setWrapStyleWord(true);
        JScrollPane emailDescriptionScrollPane = new JScrollPane(emailDescriptionTextArea);
        emailDescriptionScrollPane.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        emailDescriptionScrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton sendEmailButton = new JButton("Send Email");
        JPanel sendBtnWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        sendBtnWrap.add(sendEmailButton);
        sendBtnWrap.setAlignmentX(Component.LEFT_ALIGNMENT);

        emailPanel.add(emailDescriptionLabel);
        emailPanel.add(Box.createVerticalStrut(8));
        emailPanel.add(emailDescriptionScrollPane);
        emailPanel.add(Box.createVerticalStrut(8));
        emailPanel.add(sendBtnWrap);

        return emailPanel;
    }

    private JPanel createElementForFilter(Font labelFont, JButton exportButton){
        JPanel filterPanel = new JPanel();
        filterPanel.setLayout(new BoxLayout(filterPanel, BoxLayout.Y_AXIS));

        //title
        JLabel filterPanelTitle = new JLabel("Generate Report by:");
        filterPanelTitle.setFont(new Font("Serif", Font.BOLD, 22));
        filterPanelTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        //left side
        JLabel programLabel = new JLabel("Program: ");
        programLabel.setFont(labelFont);
        JLabel yearOfStudyLabel = new JLabel("Year of Study: ");
        yearOfStudyLabel.setFont(labelFont);
        JLabel semesterLabel = new JLabel("Semester: ");
        semesterLabel.setFont(labelFont);
        JLabel statusLabel = new JLabel("Document's Status: ");
        statusLabel.setFont(labelFont);

        //right side
        JTextField programTextField = new JTextField("");
        programTextField.setPreferredSize(new Dimension(280,30));
        programTextField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        this.programTextField = programTextField;

        JTextField yearStudyTextField = new JTextField("");
        yearStudyTextField.setPreferredSize(new Dimension(280,30));
        yearStudyTextField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        this.yearStudyTextField = yearStudyTextField;

        ButtonGroup sem_year_group = new ButtonGroup();
        semesterRadioButton = new JRadioButton("by semester", true);
        JRadioButton yearRadioButton = new JRadioButton("by year");
        JPanel sem_yearPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        sem_yearPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        sem_year_group.add(semesterRadioButton);
        sem_year_group.add(yearRadioButton);
        sem_yearPanel.add(semesterRadioButton);
        sem_yearPanel.add(yearRadioButton);

        JLabel statusResultLabel = new JLabel("Not Available");
        statusResultLabel.setFont(labelFont);
        statusResultLabel.setForeground(Color.red);
        this.statusResult = statusResultLabel;

        //panel (left side + right side)
        JPanel rowProgram = new JPanel(new BorderLayout(8,0));
        rowProgram.setAlignmentX(Component.LEFT_ALIGNMENT);
        rowProgram.add(programLabel, BorderLayout.WEST);
        rowProgram.add(programTextField, BorderLayout.CENTER);

        JPanel rowYearOfStudy = new JPanel(new BorderLayout());
        rowYearOfStudy.setAlignmentX(Component.LEFT_ALIGNMENT);
        rowYearOfStudy.add(yearOfStudyLabel, BorderLayout.WEST);
        rowYearOfStudy.add(yearStudyTextField, BorderLayout.CENTER);

        JPanel rowSemester = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        rowSemester.setAlignmentX(Component.LEFT_ALIGNMENT);
        rowSemester.add(semesterLabel);
        rowSemester.add(sem_yearPanel);

        JPanel rowStatus = new JPanel(new BorderLayout(8,0));
        rowStatus.setAlignmentX(Component.LEFT_ALIGNMENT);
        rowStatus.add(statusLabel, BorderLayout.WEST);
        rowStatus.add(statusResultLabel, BorderLayout.CENTER);

        //add to filter panel
        filterPanel.add(filterPanelTitle);
        filterPanel.add(Box.createVerticalStrut(8));
        filterPanel.add(rowProgram);
        filterPanel.add(Box.createVerticalStrut(8));
        filterPanel.add(rowYearOfStudy);
        filterPanel.add(Box.createVerticalStrut(8));
        filterPanel.add(rowSemester);
        filterPanel.add(Box.createVerticalStrut(8));
        filterPanel.add(rowStatus);
        filterPanel.add(Box.createVerticalStrut(6));

        //button events
        List<Student> studentInfoList = Student.loadData(ResourceManager.getStudentDataPath());
        exportButton.addActionListener(e -> exportToPdf(studentInfoList));
        semesterRadioButton.addActionListener(e -> updateStatus());
        yearRadioButton.addActionListener(e -> updateStatus());
        checkProgram();
        checkYearStudy();

        return filterPanel;
    }

    private JPanel createFilterAndEmailSection(Font labelFont, JButton exportButton){
        JPanel filterAndEmailPanel = new JPanel();
        filterAndEmailPanel.setPreferredSize(new Dimension(650,0));
        filterAndEmailPanel.setBackground(new Color(245,245,245)); 
        filterAndEmailPanel.setBorder(BorderFactory.createTitledBorder("Filters & Email"));
        filterAndEmailPanel.setOpaque(true);
        filterAndEmailPanel.setLayout(new BoxLayout(filterAndEmailPanel, BoxLayout.Y_AXIS));

        filterAndEmailPanel.add(createElementForFilter(labelFont, exportButton));
        filterAndEmailPanel.add(Box.createVerticalStrut(12));
        filterAndEmailPanel.add(createElementForEmail());

        return filterAndEmailPanel;

    }

    private JPanel createSettingSection(Font labelFont){
        JPanel settingPanel = new JPanel();
        settingPanel.setPreferredSize(new Dimension(350,0));
        settingPanel.setLayout(new BoxLayout(settingPanel, BoxLayout.Y_AXIS));
        
        //Elements
        JLabel settingPanelTitle = new JLabel("Default Settings");
        settingPanelTitle.setFont(new Font("Serif", Font.BOLD, 25));
        settingPanelTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel folderPathLabel = new JLabel("Folder Path: ");
        folderPathLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel savedFolderPathLabel = new JLabel("D:\\");
        savedFolderPathLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        this.savedFolderPath = savedFolderPathLabel.getText();
        
        JLabel documentLogoLabel = new JLabel("Document's logo:");
        documentLogoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton browseFolderPathButton = new JButton("Browse");
        browseFolderPathButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        browseFolderPathButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel chosenDocumentLogoLabel = new JLabel("defaultLogo.png");
        chosenDocumentLogoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        this.chosenDocumentLogoPath = ResourceManager.getDefultLogoDataPath();
        this.chosenDocumentLogoLabel = chosenDocumentLogoLabel; 
        
        JButton browseLogoButton = new JButton("Browse");
        browseLogoButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        browseLogoButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel emailFormatLabel = new JLabel("Email Format: ");
        emailFormatLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        emailFormatLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel savedEmailFormatLabel = new JLabel("Default Email Description");
        savedEmailFormatLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        this.savedEmailFormat = savedEmailFormatLabel.getText();

        JTextField emailFormatTextField = new JTextField("");
        emailFormatTextField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        emailFormatTextField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton resetSettingsButton = new JButton("Reset");
        resetSettingsButton.setPreferredSize(new Dimension(120, 35));
        
        JPanel resetButtonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        resetButtonPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        resetButtonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        resetButtonPanel.add(resetSettingsButton);

        //Set Font
        folderPathLabel.setFont(labelFont);
        documentLogoLabel.setFont(labelFont);
        emailFormatLabel.setFont(labelFont);

        //adding element to the panel
        settingPanel.add(settingPanelTitle);
        settingPanel.add(Box.createVerticalStrut(20));

        settingPanel.add(folderPathLabel);
        settingPanel.add(Box.createVerticalStrut(5));
        settingPanel.add(savedFolderPathLabel);
        settingPanel.add(Box.createVerticalStrut(5));

        settingPanel.add(browseFolderPathButton);
        settingPanel.add(Box.createVerticalStrut(15));
        settingPanel.add(documentLogoLabel);
        settingPanel.add(Box.createVerticalStrut(5));
        settingPanel.add(chosenDocumentLogoLabel);
        settingPanel.add(Box.createVerticalStrut(10));
        settingPanel.add(browseLogoButton);
        settingPanel.add(Box.createVerticalStrut(15));

        settingPanel.add(emailFormatLabel);
        settingPanel.add(Box.createVerticalStrut(5));
        settingPanel.add(savedEmailFormatLabel);
        settingPanel.add(Box.createVerticalStrut(5));
        settingPanel.add(emailFormatTextField);
        settingPanel.add(Box.createVerticalStrut(20));

        settingPanel.add(resetButtonPanel);
        settingPanel.add(Box.createVerticalGlue());

        //button events
        resetSettingsButton.addActionListener(e -> resetSettings(savedFolderPathLabel, chosenDocumentLogoLabel, savedEmailFormatLabel));
        browseFolderPathButton.addActionListener(e -> browseFolderPath(savedFolderPathLabel));
        browseLogoButton.addActionListener((actionEvent) -> browseLogoPath());

        return settingPanel;
    }

    private void createHeaderAndBody(JPanel mainPanel){
        Font labelFont = new Font("Times New Roman", Font.BOLD, 18);
        
        //Header
        JPanel headerPanel = new JPanel(new BorderLayout());

        Font headerFont = new Font("Serif", Font.BOLD, 25);
        JLabel headerLabel = new JLabel("Academic Performance Reporting", JLabel.CENTER);
        headerLabel.setFont(headerFont);

        JButton backButton = new JButton("Back");
        JButton exportButton = new JButton("Export");

        //HEADER CONFIGURATION
        headerPanel.add(backButton, BorderLayout.WEST);
        headerPanel.add(headerLabel, BorderLayout.CENTER);
        headerPanel.add(exportButton, BorderLayout.EAST);

        //BODY
        JPanel bodyPanel = new JPanel(new BorderLayout(10,0));

        //BODY CONFIGURATION 
        bodyPanel.add(createFilterAndEmailSection(labelFont, exportButton), BorderLayout.CENTER);        
        bodyPanel.add(createSettingSection(labelFont), BorderLayout.EAST);

        //MAIN PANEL CONFIGURATION 
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(bodyPanel, BorderLayout.CENTER);
        
        //button events
        backButton.addActionListener(e -> goBack());
    }
}