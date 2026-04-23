import javax.swing.table.DefaultTableModel;
import java.io.*;

class SiswaRepository {

    private final String FILE_NAME = "siswa.csv";

    public void load(DefaultTableModel model) {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;

            while ((line = br.readLine()) != null) {
                String[] d = line.split("\\|");

                if (d.length == 3) {
                    model.addRow(new Object[]{d[0], d[1], d[2]});
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void save(DefaultTableModel model) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME))) {

            for (int i = 0; i < model.getRowCount(); i++) {
                bw.write(
                        model.getValueAt(i, 0) + "|" +
                                model.getValueAt(i, 1) + "|" +
                                model.getValueAt(i, 2)
                );
                bw.newLine();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}