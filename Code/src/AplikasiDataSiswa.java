import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;

// Custom Exception untuk menangani NIS yang duplikat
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
    private final String FILE_NAME = "siswa.csv";

    public AplikasiDataSiswa() {
        setTitle("Aplikasi Data Siswa Perpustakaan SMP");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Membuka aplikasi di tengah layar
        setLayout(new BorderLayout(10, 10));

        // ==========================================
        // 1. BAGIAN UTARA (Judul, Form Entri, Tombol)
        // ==========================================
        JPanel panelUtara = new JPanel(new BorderLayout());

        // --- Judul Program ---
        JLabel lblJudul = new JLabel("MANAJEMEN DATA SISWA PERPUSTAKAAN", SwingConstants.CENTER);
        lblJudul.setFont(new Font("Arial", Font.BOLD, 18));
        lblJudul.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        panelUtara.add(lblJudul, BorderLayout.NORTH);

        // --- Form Entri Data ---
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

        // --- Tombol CRUD ---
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

        // Masukkan semua elemen atas ke area NORTH dari Frame Utama
        add(panelUtara, BorderLayout.NORTH);


        // ==========================================
        // 2. BAGIAN TENGAH (Tabel Data)
        // ==========================================
        String[] columns = {"NIS", "Nama Siswa", "Alamat"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Mencegah edit langsung di sel tabel
            }
        };
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));

        // Tabel diletakkan di CENTER agar ukurannya otomatis mengisi sisa layar
        add(scrollPane, BorderLayout.CENTER);

        // ==========================================
        // 3. Inisialisasi Event dan Data
        // ==========================================
        initListeners();
        loadDataFromFile();
    }

    private void initListeners() {
        // Event READ: Mengisi form saat baris tabel diklik
        table.getSelectionModel().addListSelectionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                txtNis.setText(tableModel.getValueAt(selectedRow, 0).toString());
                txtNis.setEditable(false); // Kunci NIS agar tidak bisa diubah saat update
                txtNama.setText(tableModel.getValueAt(selectedRow, 1).toString());
                txtAlamat.setText(tableModel.getValueAt(selectedRow, 2).toString());
            }
        });

        // Event CREATE
        btnCreate.addActionListener(e -> {
            try {
                String nis = txtNis.getText().trim();
                String nama = txtNama.getText().trim();
                String alamat = txtAlamat.getText().trim();

                if (nis.isEmpty() || nama.isEmpty() || alamat.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Semua field harus diisi!");
                    return;
                }

                // Cek duplikasi NIS
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    if (tableModel.getValueAt(i, 0).toString().equals(nis)) {
                        throw new DuplicateNISException("Error: Data NIS (" + nis + ") sudah terdaftar!");
                    }
                }

                tableModel.addRow(new Object[]{nis, nama, alamat});
                saveDataToFile();
                clearForm();
                JOptionPane.showMessageDialog(this, "Data berhasil ditambahkan!");

            } catch (DuplicateNISException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Kesalahan Duplikasi", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Event UPDATE
        btnUpdate.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                tableModel.setValueAt(txtNama.getText().trim(), selectedRow, 1);
                tableModel.setValueAt(txtAlamat.getText().trim(), selectedRow, 2);
                saveDataToFile();
                clearForm();
                JOptionPane.showMessageDialog(this, "Data berhasil diperbarui!");
            } else {
                JOptionPane.showMessageDialog(this, "Pilih baris data yang ingin diubah pada tabel.");
            }
        });

        // Event DELETE
        btnDelete.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                int confirm = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus data ini?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    tableModel.removeRow(selectedRow);
                    saveDataToFile();
                    clearForm();
                    JOptionPane.showMessageDialog(this, "Data berhasil dihapus!");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Pilih baris data yang ingin dihapus pada tabel.");
            }
        });

        // Event CLEAR
        btnClear.addActionListener(e -> clearForm());
    }

    private void clearForm() {
        txtNis.setText("");
        txtNis.setEditable(true); // Kembalikan editability NIS
        txtNama.setText("");
        txtAlamat.setText("");
        table.clearSelection();
    }

    private void loadDataFromFile() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            System.out.println("File " + FILE_NAME + " tidak ditemukan. File baru akan dibuat otomatis saat menyimpan data.");
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length == 3) {
                    tableModel.addRow(new Object[]{data[0], data[1], data[2]});
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Gagal membaca file: " + e.getMessage(), "Error File", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveDataToFile() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                String nis = tableModel.getValueAt(i, 0).toString();
                String nama = tableModel.getValueAt(i, 1).toString();
                String alamat = tableModel.getValueAt(i, 2).toString();

                bw.write(nis + "," + nama + "," + alamat);
                bw.newLine();
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan ke file: " + e.getMessage(), "Error File", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new AplikasiDataSiswa().setVisible(true);
        });
    }
}