import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class Main {
    static final String KODE_SKRIPSI = "SKR";

    public static void main(String[] args) throws IOException {
        if (args.length != 3) {
            System.out.println("Penggunaan: java Main matakuliah.csv prasyarat.csv mhs_xx.txt");
            return;
        }

        MyList<Course> semua = new MyList<>();
        CourseGraph graf = new CourseGraph();
        bacaMatakuliah(args[0], semua, graf);
        bacaPrasyarat(args[1], graf);

        MyMap<String, Boolean> lulus = new MyMap<>();
        boolean ganjil = bacaMahasiswa(args[2], lulus);

        MyList<String> bisa = new MyList<>();
        MyList<String> belum = new MyList<>();

        for (int i = 0; i < semua.size(); i++) {
            Course c = semua.get(i);
            String kode = c.getKode();

            if (lulus.containsKey(kode)) continue;

            if (kode.equals(KODE_SKRIPSI)) {
                if (semuaWajibLulus(semua, lulus)) bisa.add(format(c));
                continue;
            }

            if (!c.isOfferedIn(ganjil)) continue;

            if (graf.prereqsSatisfied(kode, lulus)) {
                bisa.add(format(c));
            } else {
                belum.add(graf.alasan(kode, lulus));
            }
        }

        System.out.println("Daftar MK yang bisa diambil:");
        for (int i = 0; i < bisa.size(); i++) {
            System.out.println(String.format("%2d. ", i + 1) + bisa.get(i));
        }
        System.out.println();
        System.out.println("Daftar MK yang belum bisa diambil semester depan:");
        if (belum.isEmpty()) System.out.println("(tidak ada)");
        for (int i = 0; i < belum.size(); i++) {
            System.out.println(belum.get(i));
        }
        System.out.println();
        System.out.println("Persyaratan khusus : Skripsi hanya bisa diambil setelah semua MK wajib diambil");
    }

    static boolean semuaWajibLulus(MyList<Course> semua, MyMap<String, Boolean> lulus) {
        for (int i = 0; i < semua.size(); i++) {
            String kode = semua.get(i).getKode();
            if (!kode.equals(KODE_SKRIPSI) && !lulus.containsKey(kode)) return false;
        }
        return true;
    }

    static String format(Course c) {
        return String.format("%-5s%-48s%d SKS", c.getKode(), c.getNama(), c.getSks());
    }

    static void bacaMatakuliah(String path, MyList<Course> semua, CourseGraph graf) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String baris;
            while ((baris = br.readLine()) != null) {
                Course c = Course.fromCsvLine(baris);
                if (c == null) continue;
                semua.add(c);
                graf.addCourse(c);
            }
        }
    }

    static void bacaPrasyarat(String path, CourseGraph graf) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String baris;
            while ((baris = br.readLine()) != null) {
                baris = baris.trim();
                if (baris.isEmpty()) continue;
                String[] p = baris.split(";");
                if (p[0].trim().equalsIgnoreCase("prasyarat")) continue;
                graf.addPrereq(p[0].trim(), p[1].trim());
            }
        }
    }

    static boolean bacaMahasiswa(String path, MyMap<String, Boolean> lulus) throws IOException {
        boolean ganjil = true;
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String baris;
            while ((baris = br.readLine()) != null) {
                baris = baris.trim();
                int eq = baris.indexOf('=');
                if (eq < 0) continue;
                String kunci = baris.substring(0, eq).trim();
                String nilai = baris.substring(eq + 1).trim();
                if (kunci.equals("semester_berikutnya")) {
                    ganjil = nilai.equalsIgnoreCase("ganjil");
                } else if (kunci.equals("lulus")) {
                    String[] kode = nilai.split(",");
                    for (int i = 0; i < kode.length; i++) {
                        String k = kode[i].trim();
                        if (!k.isEmpty()) lulus.put(k, Boolean.TRUE);
                    }
                }
            }
        }
        return ganjil;
    }
}