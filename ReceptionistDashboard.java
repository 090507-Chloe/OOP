// LAYER: UI (layout unchanged) | PILLAR: Inheritance (extends DashboardPanel) + Polymorphism (repository interfaces)
import abstraction.AppointmentRepository;
import abstraction.PatientRepository;
import exception.DatabaseException;
import exception.ValidationException;
import model.Appointment;
import model.Patient;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

/** Receptionist: patient list, patient registration, and appointments. */
public class ReceptionistDashboard extends DashboardPanel {

    private final DefaultTableModel patientModel = Theme.model(
            new String[]{"ID", "Name", "Sex", "Contact", "Registered"},
            new Object[0][]);

    private final PatientRepository patients;
    private final AppointmentRepository appointments;

    public ReceptionistDashboard(String username, Runnable onLogout,
                                 PatientRepository patients, AppointmentRepository appointments) {
        super("Receptionist", username, onLogout);
        this.patients = patients;
        this.appointments = appointments;
        refreshPatients();
        addPage("Patients", patientsPage());
        addPage("Register Patient", registerPage());
        addPage("Appointments", appointmentsPage());
    }

    /** Reloads the Patients table from the repository. */
    private void refreshPatients() {
        try {
            List<Patient> all = patients.findAll();
            patientModel.setRowCount(0);
            for (Patient p : all) {
                patientModel.addRow(new Object[]{p.getId(), p.getFullName(), p.getSex(),
                        p.getContactNumber(), Formats.date(p.getRegisteredDate())});
            }
        } catch (DatabaseException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private JComponent patientsPage() {
        JTable table = Theme.table(patientModel);
        Theme.HintField search = Theme.searchField("Search patients by name, ID or contact...");
        Theme.attachFilter(table, search);

        Theme.RoundedButton register = new Theme.RoundedButton("+ Register patient");
        register.addActionListener(e -> showPage("Register Patient"));

        JPanel body = new JPanel(new BorderLayout(0, 18));
        body.setOpaque(false);
        body.add(Theme.toolbar(search, register), BorderLayout.NORTH);
        body.add(Theme.scrollPane(table), BorderLayout.CENTER);

        return Theme.page("Patients", "Find and manage registered patients.", body);
    }

    private JComponent registerPage() {
        JTextField name = Theme.textField();
        JSpinner birth = Theme.dateSpinner();
        JComboBox<String> sex = Theme.comboBox("Female", "Male");
        JTextField contact = Theme.textField();
        JTextField address = Theme.textField();
        JTextField guardian = Theme.textField();

        JPanel grid = new JPanel(new GridLayout(0, 2, 22, 18));
        grid.setOpaque(false);
        grid.add(Theme.labeled("Full name", name));
        grid.add(Theme.labeled("Date of birth", birth));
        grid.add(Theme.labeled("Sex", sex));
        grid.add(Theme.labeled("Contact number", contact));
        grid.add(Theme.labeled("Address", address));
        grid.add(Theme.labeled("Guardian / emergency contact", guardian));

        Theme.RoundedButton save = new Theme.RoundedButton("Save patient");
        Theme.RoundedButton clear = new Theme.RoundedButton("Clear", true);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        buttons.setOpaque(false);
        buttons.add(save);
        buttons.add(clear);

        Theme.RoundedPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 24));
        card.add(grid, BorderLayout.CENTER);
        card.add(buttons, BorderLayout.SOUTH);

        clear.addActionListener(e -> {
            name.setText("");
            contact.setText("");
            address.setText("");
            guardian.setText("");
        });

        save.addActionListener(e -> {
            if (name.getText().isBlank() || contact.getText().isBlank()) {
                JOptionPane.showMessageDialog(this, "Name and contact number are required.");
                return;
            }
            try {
                LocalDate dob = ((Date) birth.getValue()).toInstant()
                        .atZone(ZoneId.systemDefault()).toLocalDate();
                // id == null -> the repository assigns the next P-XXXX id
                Patient p = new Patient(null, name.getText(), (String) sex.getSelectedItem(), dob,
                        contact.getText(), address.getText(), guardian.getText(), LocalDate.now());
                patients.save(p);
                refreshPatients();
                JOptionPane.showMessageDialog(this, "Patient registered with ID " + p.getId() + ".");
                clear.doClick();
                showPage("Patients");
            } catch (ValidationException | DatabaseException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.add(card, BorderLayout.NORTH);

        return Theme.page("Register Patient", "Enter the patient's basic information.", body);
    }

    private JComponent appointmentsPage() {
        DefaultTableModel model = Theme.model(
                new String[]{"Time", "Patient", "Doctor", "Reason", "Status"},
                new Object[0][]);
        try {
            for (Appointment a : appointments.findByDate(LocalDate.now())) {
                model.addRow(new Object[]{Formats.time(a.getAppointmentTime()), a.getPatientName(),
                        a.getDoctorName(), a.getReason(), a.getStatus()});
            }
        } catch (DatabaseException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
        JTable table = Theme.table(model);

        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.add(Theme.scrollPane(table), BorderLayout.CENTER);

        return Theme.page("Appointments", "Today's schedule.", body);
    }
}
