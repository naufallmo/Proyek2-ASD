public class CourseGraph {
    private MyMap<String, Course> courses = new MyMap<>();
    private MyMap<String, MyList<String>> prereqs = new MyMap<>();

    public void addCourse(Course c) {
        courses.put(c.getKode(), c);
        if (!prereqs.containsKey(c.getKode())) {
            prereqs.put(c.getKode(), new MyList<String>());
        }
    }

    public void addPrereq(String prasyarat, String mk) {
        if (!prereqs.containsKey(mk)) {
            prereqs.put(mk, new MyList<String>());
        }
        MyList<String> daftar = prereqs.get(mk);
        if (!daftar.contains(prasyarat)) {
            daftar.add(prasyarat);
        }
    }

    public MyList<String> getPrereqs(String kode) {
        MyList<String> daftar = prereqs.get(kode);
        if (daftar == null) {
            return new MyList<String>();
        }
        return daftar;
    }

    public boolean prereqsSatisfied(String kode, MyMap<String, Boolean> lulus) {
        MyList<String> daftar = getPrereqs(kode);
        for (int i = 0; i < daftar.size(); i++) {
            if (!lulus.containsKey(daftar.get(i))) {
                return false;
            }
        }
        return true;
    }

    public MyList<String> findRootCauses(String kode, MyMap<String, Boolean> lulus) {
        MyList<String> hasil = new MyList<String>();
        if (prereqsSatisfied(kode, lulus)) {
            return hasil; // tidak ditolak karena prasyarat
        }
        MyMap<String, Boolean> visited = new MyMap<String, Boolean>();
        visited.put(kode, true);
        dfs(kode, lulus, visited, hasil);
        return hasil;
    }

    private void dfs(String kode, MyMap<String, Boolean> lulus,
                     MyMap<String, Boolean> visited, MyList<String> hasil) {
        MyList<String> daftar = getPrereqs(kode);
        boolean adaBelumLulus = false;

        for (int i = 0; i < daftar.size(); i++) {
            String p = daftar.get(i);
            if (lulus.containsKey(p)) {
                continue; // sudah lulus, tidak perlu ditelusuri
            }
            adaBelumLulus = true;
            if (!visited.containsKey(p)) {
                visited.put(p, true);
                dfs(p, lulus, visited, hasil); // telusuri ke belakang
            }
        }

        if (!adaBelumLulus && !hasil.contains(kode)) {
            hasil.add(kode);
        }
    }
}
