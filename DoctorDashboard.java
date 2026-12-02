// LAYER: UI (layout unchanged) | PILLAR: Inheritance (extends DashboardPanel) + Polymorphism (repository interfaces)
import abstraction.AppointmentRepository;
import abstraction.ConsultationRepository;
import exception.DatabaseException;
import exception.ValidationException;
import model.Appointment;
import model.Consultation;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Doctor: today's queue, consultation form, and patient records. */
public class DoctorDashboard extends DashboardPanel {

    private final DefaultTableModel recordModel = Theme.model(
            new String[]{"Date", "Patient", "Diagnosis", "Prescription"},
            new Object[0][]);

    private final AppointmentRepository appointments;
    private final ConsultationRepository consultations;
    private final String doctorUsername;

    /** Today's patients still to be seen (everything except "Done"). */
    private final List<Appointment> queue = new ArrayList<>();

    public DoctorDashboard(String username, Runnable onLogout,
                           AppointmentRepository appointments, ConsultationRepository consultations) {
        super("Doctor", username, onLogout);
        this.appointments = appointments;
        this.consultations = consultations;
        this.doctorUsername = username;
        loadQueue();
        refreshRecords();
        addPage("Today's Queue", queuePage());
        addPage("Consultation", consultationPage());
        addPage("Patient Records", recordsPage());
    }

    private void loadQueue() {
        try {
            for (Appointment a : appointments.findByDate(LocalDate.now())) {
                if (!"Done".equals(a.getStatus())) {
                    queue.add(a);
                }
            }
        } catch (DatabaseException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    /** Reloads Patient Records from the repository (newest on top). */
    private void refreshRecords() {
        try {
            List<Consultation> all = consultations.findAll();
            recordModel.setRowCount(0);
            for (Consultation c : all) {
                recordModel.addRow(new Object[]{Formats.date(c.getConsultationDate()), c.getPatientName(),
                        c.getDiagnosis(), c.getPrescription()});
            }
        } catch (DatabaseException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private JComponent queuePage() {
        JPanel stats = new JPanel(new GridLayout(1, 3, 18, 0));
        stats.setOpaque(false);
        stats.add(Theme.statBox("Waiting", "4", "patients"));
        stats.add(Theme.statBox("Seen today", "9", "patients"));
        stats.add(Theme.statBox("Next", "10:00", "Juan Dela Cruz"));

        DefaultTableModel model = Theme.model(
                new String[]{"Time", "Patient", "Reason", "Status"},
                new Object[0][]);
        for (Appointment a : queue) {
            model.addRow(new Object[]{Formats.time(a.getAppointmentTime()), a.getPatientName(),
                    a.getReason(), a.getStatus()});
        }
        JTable table = Theme.table(model);

        JPanel body = new JPanel(new BorderLayout(0, 24));
        body.setOpaque(false);
        body.add(stats, BorderLayout.NORTH);
        body.add(Theme.scrollPane(table), BorderLayout.CENTER);

        return Theme.page("Today's Queue", "Patients assigned to you today.", body);
    }

    private JComponent consultationPage() {
        String[] names = new String[queue.size()];
        for (int i = 0; i < names.length; i++) {
            names[i] = queue.get(i).getPatientName();
        }
        JComboBox<String> patient = Theme.comboBox(names);
        JScrollPane diagnosis = Theme.textArea(4);
        JScrollPane prescription = Theme.textArea(4);

        JPanel form = Theme.stack();
        form.add(Theme.labeled("Patient", patient));
        form.add(Box.createVerticalStrut(16));
        form.add(Theme.labeled("Diagnosis / notes", diagnosis));
        form.add(Box.createVerticalStrut(16));
        form.add(Theme.labeled("Prescription", prescription));
        form.add(Box.createVerticalStrut(20));

        Theme.RoundedButton save = new Theme.RoundedButton("Save consultation");
        form.add(Theme.left(save));

        save.addActionListener(e -> {
            JTextArea d = (JTextArea) diagnosis.getViewport().getView();
            JTextArea p = (JTextArea) prescription.getViewport().getView();
            if (d.getText().isBlank()) {
                JOptionPane.showMessageDialog(this, "Please enter a diagnosis or notes.");
                return;
            }
            int idx = patient.getSelectedIndex();
            if (idx < 0) {
                JOptionPane.showMessageDialog(this, "No patient is waiting in today's queue.");
                return;
            }
            try {
                Consultation c = new Consultation(0, queue.get(idx).getPatientId(), doctorUsername,
                        LocalDate.now(), d.getText(), p.getText());
                consultations.save(c);
                refreshRecords();
                d.setText("");
                p.setText("");
                JOptionPane.showMessageDialog(this, "Consultation saved.");
                showPage("Patient Records");
            } catch (ValidationException | DatabaseException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        Theme.RoundedPanel card = Theme.card();
        card.setLayout(new BorderLayout());
        card.add(form, BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.add(card, BorderLayout.NORTH);

        return Theme.page("Consultation", "Record diagnosis and prescription.", body);
    }

    private JComponent recordsPage() {
        JTable table = Theme.table(recordModel);
        Theme.HintField search = Theme.searchField("Search records...");
        Theme.attachFilter(table, search);

        JPanel body = new JPanel(new BorderLayout(0, 18));
        body.setOpaque(false);
        body.add(Theme.toolbar(search, null), BorderLayout.NORTH);
        body.add(Theme.scrollPane(table), BorderLayout.CENTER);

        return Theme.page("Patient Records", "Past consultations and prescriptions.", body);
    }
}
