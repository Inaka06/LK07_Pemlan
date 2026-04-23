import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

// Custom Exception
class DuplicateNISException extends Exception {
    public DuplicateNISException(String message) {
        super(message);
    }
}

public class AplikasiDataSiswa extends JFrame {

    private JTextField txtNis, txtNama, txtAlamat;
    private JButton btnCreate, btnUpdate, btnDelete, btnClear;
    private JTable table;
    private DefaultTableModel tableModel;

    private final SiswaRepository repo = new SiswaRepository();

    public AplikasiDataSiswa() {

        setTitle("Aplikasi Data Siswa Perpustakaan SMP");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        initUI();
        initListeners();

        repo.load(tableModel);
    }

    // =========================
    // UI (TETAP 100% SAMA)
    // =========================
    private void initUI() {

        JPanel panelUtara = new JPanel(new BorderLayout());

        JLabel lblJudul = new JLabel(
                "MANAJEMEN DATA SISWA PERPUSTAKAAN",
                SwingConstants.CENTER
        );

        lblJudul.setFont(new Font("Arial", Font.BOLD, 18));
        lblJudul.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        panelUtara.add(lblJudul, BorderLayout.NORTH);

        JPanel panelEntri = new JPanel(new GridLayout(3, 2, 5, 5));
        panelEntri.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        panelEntri.add(new JLabel("NIS (Nomor Induk Sekolah):"));
        txtNis = new JTextField();
        panelEntri.add(txtNis);

        panelEntri.add(new JLabel("Nama Siswa:"));
        txtNama = new JTextField();
        panelEntri.add(txtNama);

        panelEntri.add(new JLabel("Alamat:"));
        txtAlamat = new JTextField();
        panelEntri.add(txtAlamat);

        panelUtara.add(panelEntri, BorderLayout.CENTER);

        JPanel panelTombol = new JPanel(new FlowLayout());

        btnCreate = new JButton("CREATE");
        btnUpdate = new JButton("UPDATE");
        btnDelete = new JButton("DELETE");
        btnClear = new JButton("CLEAR FORM");

        panelTombol.add(btnCreate);
        panelTombol.add(btnUpdate);
        panelTombol.add(btnDelete);
        panelTombol.add(btnClear);

        panelUtara.add(panelTombol, BorderLayout.SOUTH);

        add(panelUtara, BorderLayout.NORTH);

        // TABLE
        String[] columns = {"NIS", "Nama Siswa", "Alamat"};

        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        table = new JTable(tableModel);

        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    // =========================
    // EVENT LOGIC
    // =========================
    private void initListeners() {

        // SELECT
        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;

            int row = table.getSelectedRow();
            if (row >= 0) {
                txtNis.setText(tableModel.getValueAt(row, 0).toString());
                txtNis.setEditable(false);
                txtNama.setText(tableModel.getValueAt(row, 1).toString());
                txtAlamat.setText(tableModel.getValueAt(row, 2).toString());
            }
        });

        // CREATE
        btnCreate.addActionListener(e -> {
            try {
                String nis = txtNis.getText().trim();
                String nama = txtNama.getText().trim();
                String alamat = txtAlamat.getText().trim();

                if (nis.isEmpty() || nama.isEmpty() || alamat.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Field kosong!");
                    return;
                }

                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    if (tableModel.getValueAt(i, 0).toString().equals(nis)) {
                        throw new DuplicateNISException("NIS sudah ada!");
                    }
                }

                tableModel.addRow(new Object[]{nis, nama, alamat});
                repo.save(tableModel);
                clearForm();

            } catch (DuplicateNISException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        // UPDATE
        btnUpdate.addActionListener(e -> {
            int row = table.getSelectedRow();

            if (row >= 0) {
                tableModel.setValueAt(txtNama.getText(), row, 1);
                tableModel.setValueAt(txtAlamat.getText(), row, 2);

                repo.save(tableModel);
                clearForm();
            }
        });

        // DELETE
        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow();

            if (row >= 0) {
                tableModel.removeRow(row);
                repo.save(tableModel);
                clearForm();
            }
        });

        // CLEAR
        btnClear.addActionListener(e -> clearForm());
    }

    private void clearForm() {
        txtNis.setText("");
        txtNama.setText("");
        txtAlamat.setText("");
        txtNis.setEditable(true);
        table.clearSelection();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new AplikasiDataSiswa().setVisible(true)
        );
    }
}