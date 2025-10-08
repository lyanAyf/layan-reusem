/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package project.layan.ghala;

/**
 *
 * @author star3
 */
   import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

class Patient {
    int patientId;
    String name;
    String visitCause;
    int urgencyLevel;
    Patient next, prev;

    Patient(int id, String name, String reason, int priority) {
        this.patientId = id;
        this.name = name;
        this.visitCause = reason;
        this.urgencyLevel = priority;
    }
}

class PatientRecords {
    int patientId;
    String name;
    String visitCause;
    int urgencyLevel;
    PatientRecords next;

    PatientRecords(Patient p) {
        this.patientId = p.patientId;
        this.name = p.name;
        this.visitCause = p.visitCause;
        this.urgencyLevel = p.urgencyLevel;
    }
}

class PatientManagementSystem {
    Patient head = null, tail = null;
    PatientRecords historyHead = null;

    public boolean addPatient(int id, String name, String reason, int priority) {
        Patient current = head;
        while (current != null) {
            if (current.patientId == id) return false;
            current = current.next;
        }
        Patient newP = new Patient(id, name, reason, priority);
        if (head == null) head = tail = newP;
        else {
            tail.next = newP;
            newP.prev = tail;
            tail = newP;
        }
        return true;
    }

    public boolean prioritizePatient(int id) {
        Patient current = head;
        while (current != null && current.patientId != id) current = current.next;
        if (current == null || current == head) return false;

        if (current == tail) tail = current.prev;
        if (current.prev != null) current.prev.next = current.next;
        if (current.next != null) current.next.prev = current.prev;

        current.prev = null;//to be the first one 
        current.next = head;//the first
        head.prev = current;
        head = current;

        return true;
    }

    public Patient attendPatient() {
        if (head == null) return null;
        Patient attended = head;
        head = head.next;
        if (head != null)
            head.prev = null;
        else tail = null;

        PatientRecords record = new PatientRecords(attended);
        record.next = historyHead;
        historyHead = record;

        return attended;
    }

    public String getWaitList() {
        if (head == null) return "No patients in the waiting list.";
        StringBuilder sb = new StringBuilder();
        Patient current = head;
        int i = 1;
        while (current != null) {
            sb.append("Patient #").append(i++)
              .append("\nID: ").append(current.patientId)
              .append("\nName: ").append(current.name)
              .append("\nReason: ").append(current.visitCause)
              .append("\nPriority: ").append(current.urgencyLevel)
              .append("\n----------------\n");
            current = current.next;
        }
        return sb.toString();
    }

    public String getHistory() {
        if (historyHead == null) return "No history available.";
        StringBuilder sb = new StringBuilder();
        PatientRecords current = historyHead;
        int i = 1;
        while (current != null) {
            sb.append("History #").append(i++)
              .append("\nID: ").append(current.patientId)
              .append("\nName: ").append(current.name)
              .append("\nReason: ").append(current.visitCause)
              .append("\nPriority: ").append(current.urgencyLevel)
              .append("\n----------------\n");
            current = current.next;
        }
        return sb.toString();
    }

    public Patient getLongestWaiting() {
        return head;
    }

    public String getHighPriorityPatients() {
        if (head == null) return "No patients.";
        StringBuilder sb = new StringBuilder();
        Patient current = head;
        boolean found = false;
        while (current != null) {
            if (current.urgencyLevel >= 6) {
                found = true;
                sb.append("ID: ").append(current.patientId)
                  .append("\nName: ").append(current.name)
                  .append("\nReason: ").append(current.visitCause)
                  .append("\nPriority: ").append(current.urgencyLevel)
                  .append("\n----------------\n");
            }
            current = current.next;
        }
        return found ? sb.toString() : "No high priority patients.";
    }

    public Patient searchPatient(int id) {
        Patient current = head;
        while (current != null) {
            if (current.patientId == id) return current;
            current = current.next;
        }
        return null;
    }
}

public class ClinicGUI {
    static PatientManagementSystem system = new PatientManagementSystem();

    public static void main(String[] args) {
        JFrame frame = new JFrame("Ghala & Layan Clinic");
        frame.setSize(700, 650);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());
        frame.getContentPane().setBackground(new Color(255, 245, 230));

        // شعار العيادة
ImageIcon logoIcon = new ImageIcon("C:/Users/star3/Desktop/photo_2025-04-25_21-09-10.jpg");
        Image logoImg = logoIcon.getImage().getScaledInstance(500, 300, Image.SCALE_SMOOTH);
        JLabel logoLabel = new JLabel(new ImageIcon(logoImg));
        logoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        // نص ترحيبي
        JLabel welcome = new JLabel("Welcome to Ghala & Layan Clinic");
        welcome.setFont(new Font("Serif", Font.BOLD, 22));
        welcome.setHorizontalAlignment(SwingConstants.CENTER);
        welcome.setForeground(new Color(102, 51, 0));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(255, 245, 230));
        topPanel.add(logoLabel, BorderLayout.NORTH);
        topPanel.add(welcome, BorderLayout.SOUTH);

        // الأزرار
        JPanel buttonPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        buttonPanel.setBackground(new Color(255, 245, 230));
        Color warm = new Color(255, 153, 102);

        String[] texts = {
            "Add Patient", "Prioritize Patient", "Attend Patient", "View Waiting List",
            "View History", "Show Longest Waiting", "Show High Priority", "Search by ID"
        };

        for (String txt : texts) {
            JButton btn = new JButton(txt);
            btn.setBackground(warm);
            btn.setFocusPainted(false);
            btn.setFont(new Font("SansSerif", Font.BOLD, 14));
            buttonPanel.add(btn);

            // ربط الأزرار بالوظائف
            btn.addActionListener(e -> handleButton(txt, frame));
        }

        frame.add(topPanel, BorderLayout.NORTH);
        frame.add(buttonPanel, BorderLayout.CENTER);
        frame.setVisible(true);
    }

    private static void handleButton(String action, JFrame frame) {
        switch (action) {
            case "Add Patient":
                try {
                    int id = Integer.parseInt(JOptionPane.showInputDialog("Enter ID:"));
                    String name = JOptionPane.showInputDialog("Enter Name:");
                    String reason = JOptionPane.showInputDialog("Reason:");
                    int priority = Integer.parseInt(JOptionPane.showInputDialog("Priority (1-10):"));
                    boolean added = system.addPatient(id, name, reason, priority);
                    JOptionPane.showMessageDialog(frame, added ? "Patient added!" : "ID already exists.");
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(frame, "Invalid input.");
                }
                break;
            case "Prioritize Patient":
                int pid = Integer.parseInt(JOptionPane.showInputDialog("Enter ID:"));
                boolean moved = system.prioritizePatient(pid);
                JOptionPane.showMessageDialog(frame, moved ? "Moved to front!" : "ID not found.");
                break;
            case "Attend Patient":
                Patient p = system.attendPatient();
                JOptionPane.showMessageDialog(frame, p == null ? "No patients." :
                        "Attended: " + p.name + " | Reason: " + p.visitCause);
                break;
            case "View Waiting List":
                JOptionPane.showMessageDialog(frame, system.getWaitList());
                break;
            case "View History":
                JOptionPane.showMessageDialog(frame, system.getHistory());
                break;
            case "Show Longest Waiting":
                Patient longP = system.getLongestWaiting();
                JOptionPane.showMessageDialog(frame, longP == null ? "No patients." :
                        "ID: " + longP.patientId + "\nName: " + longP.name);
                break;
            case "Show High Priority":
                JOptionPane.showMessageDialog(frame, system.getHighPriorityPatients());
                break;
            case "Search by ID":
                int sid = Integer.parseInt(JOptionPane.showInputDialog("Enter ID:"));
                Patient found = system.searchPatient(sid);
                JOptionPane.showMessageDialog(frame, found == null ? "Not found." :
                        "Name: " + found.name + "\nReason: " + found.visitCause +
                        "\nPriority: " + found.urgencyLevel);
                break;
        }
    }
}