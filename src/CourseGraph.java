public class CourseGraph {
    private MyMap<String, Course> courses = new MyMap<>();
    private MyMap<String, MyList<String>> prereqs = new MyMap<>();
    private MyList<Course> daftarMk = new MyList<>();

    public void addCourse(Course c) {
        courses.put(c.getKode(), c);
        daftarMk.add(c);
        if (!prereqs.containsKey(c.getKode())) {
            prereqs.put(c.getKode(), new MyList<String>());
        }
    }

    public MyList<Course> getAllCourses() {
        return daftarMk;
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

    public MyList<String> findMissing(String kode, MyMap<String, Boolean> lulus) {
        MyList<String> belum = new MyList<String>();
        MyMap<String, Boolean> visited = new MyMap<String, Boolean>();
        visited.put(kode, true);
        dfs(kode, lulus, visited, belum);
        return belum;
    }

    private void dfs(String kode, MyMap<String, Boolean> lulus,
                     MyMap<String, Boolean> visited, MyList<String> belum) {
        MyList<String> daftar = getPrereqs(kode);
        for (int i = 0; i < daftar.size(); i++) {
            String p = daftar.get(i);
            if (lulus.containsKey(p) || visited.containsKey(p)) {
                continue; 
            }
            visited.put(p, true);
            dfs(p, lulus, visited, belum); 
            belum.add(p);                  
        }
    }

    public String alasan(String kode, MyMap<String, Boolean> lulus) {
        MyList<String> belum = findMissing(kode, lulus);
        String s = kode + ": belum lulus ";
        for (int i = 0; i < belum.size(); i++) {
            s += belum.get(i);
            if (i < belum.size() - 1) {
                s += ", ";
            }
        }
        return s;
    }
}
