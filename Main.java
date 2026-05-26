import java.io.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

// ===== Interface =====
interface Persistable {
    void save(String fileName);
    void load(String fileName);
}

interface Searchable<T> {
    List<T> search(String keyword);
}

// ===== Exception =====
class ItemNotFoundException extends Exception {
    public ItemNotFoundException(String message) {
        super(message);
    }
}

class OutOfCopiesException extends Exception {
    public OutOfCopiesException(String message) {
        super(message);
    }
}

// ===== Item =====
abstract class Item implements Serializable {
    protected String ma;
    protected String ten;
    protected String tacGia;
    protected int namXB;
    protected int soLuong;

    public Item(String ma, String ten, String tacGia, int namXB, int soLuong) {
        this.ma = ma;
        this.ten = ten;
        this.tacGia = tacGia;
        this.namXB = namXB;
        this.soLuong = soLuong;
    }

    public abstract double getLateFeePerDay();

    public String getMa() {
        return ma;
    }

    public String getTen() {
        return ten;
    }

    public int getSoLuong() {
        return soLuong;
    }

    public void giamSoLuong() {
        soLuong--;
    }

    public void tangSoLuong() {
        soLuong++;
    }

    public void hienThi() {
        System.out.printf(
            "%s | Mã: %s | Tên: %s | Tác giả: %s | Năm XB: %d | SL: %d | Phạt/ngày: %.0f VND\n",
            getClass().getSimpleName(), ma, ten, tacGia, namXB, soLuong, getLateFeePerDay()
        );
    }
}

class Book extends Item {
    public Book(String ma, String ten, String tacGia, int namXB, int soLuong) {
        super(ma, ten, tacGia, namXB, soLuong);
    }

    @Override
    public double getLateFeePerDay() {
        return 5000;
    }
}

class Magazine extends Item {
    public Magazine(String ma, String ten, String tacGia, int namXB, int soLuong) {
        super(ma, ten, tacGia, namXB, soLuong);
    }

    @Override
    public double getLateFeePerDay() {
        return 3000;
    }
}

// ===== Person =====
abstract class Person implements Serializable {
    protected String maThe;
    protected String hoTen;

    public Person(String maThe, String hoTen) {
        this.maThe = maThe;
        this.hoTen = hoTen;
    }

    public abstract int getBorrowLimit();

    public String getMaThe() {
        return maThe;
    }

    public String getHoTen() {
        return hoTen;
    }

    public void hienThi() {
        System.out.printf(
            "%s | Mã thẻ: %s | Họ tên: %s | Giới hạn mượn: %d\n",
            getClass().getSimpleName(), maThe, hoTen, getBorrowLimit()
        );
    }
}

class Student extends Person {
    public Student(String maThe, String hoTen) {
        super(maThe, hoTen);
    }

    @Override
    public int getBorrowLimit() {
        return 5;
    }
}

class Lecturer extends Person {
    public Lecturer(String maThe, String hoTen) {
        super(maThe, hoTen);
    }

    @Override
    public int getBorrowLimit() {
        return 10;
    }
}

// ===== Loan =====
class Loan implements Serializable {
    private String maThe;
    private String maItem;
    private LocalDate ngayMuon;
    private LocalDate ngayTra;
    private double tienPhat;

    public Loan(String maThe, String maItem, LocalDate ngayMuon) {
        this.maThe = maThe;
        this.maItem = maItem;
        this.ngayMuon = ngayMuon;
        this.ngayTra = null;
        this.tienPhat = 0;
    }

    public String getMaThe() {
        return maThe;
    }

    public String getMaItem() {
        return maItem;
    }

    public LocalDate getNgayMuon() {
        return ngayMuon;
    }

    public LocalDate getNgayTra() {
        return ngayTra;
    }

    public boolean chuaTra() {
        return ngayTra == null;
    }

    public void traSach(LocalDate ngayTra, double tienPhat) {
        this.ngayTra = ngayTra;
        this.tienPhat = tienPhat;
    }

    public void hienThi() {
        System.out.printf(
            "Mã thẻ: %s | Mã tài liệu: %s | Ngày mượn: %s | Ngày trả: %s | Tiền phạt: %.0f VND\n",
            maThe,
            maItem,
            ngayMuon,
            ngayTra == null ? "Chưa trả" : ngayTra,
            tienPhat
        );
    }
}

// ===== Library Manager =====
class LibraryManager implements Persistable, Searchable<Item> {
    private List<Item> items = new ArrayList<>();
    private List<Person> members = new ArrayList<>();
    private List<Loan> loans = new ArrayList<>();

    public void taoDuLieuMau() {
        if (!items.isEmpty()) return;

        items.add(new Book("B01", "Lập trình Java", "Nguyễn Văn A", 2023, 3));
        items.add(new Book("B02", "Cấu trúc dữ liệu", "Trần Văn B", 2022, 2));
        items.add(new Book("B03", "Cơ sở dữ liệu", "Lê Văn C", 2021, 4));
        items.add(new Magazine("M01", "Tạp chí CNTT", "NXB Giáo dục", 2024, 5));

        members.add(new Student("SV1", "Nguyễn Minh Anh"));
        members.add(new Lecturer("GV1", "Trần Quốc Huy"));
    }

    public void themItem(Item item) {
        items.add(item);
    }

    public void themMember(Person person) {
        members.add(person);
    }

    public Item timItemTheoMa(String ma) throws ItemNotFoundException {
        for (Item item : items) {
            if (item.getMa().equalsIgnoreCase(ma)) {
                return item;
            }
        }
        throw new ItemNotFoundException("Không tìm thấy tài liệu có mã: " + ma);
    }

    public Person timMemberTheoMa(String maThe) throws Exception {
        for (Person p : members) {
            if (p.getMaThe().equalsIgnoreCase(maThe)) {
                return p;
            }
        }
        throw new Exception("Không tìm thấy thành viên có mã thẻ: " + maThe);
    }

    public int demSoSachDangMuon(String maThe) {
        int count = 0;
        for (Loan loan : loans) {
            if (loan.getMaThe().equalsIgnoreCase(maThe) && loan.chuaTra()) {
                count++;
            }
        }
        return count;
    }

    public void muonSach(String maThe, String maItem) throws Exception {
        Person person = timMemberTheoMa(maThe);
        Item item = timItemTheoMa(maItem);

        if (item.getSoLuong() <= 0) {
            throw new OutOfCopiesException("Tài liệu đã hết số lượng.");
        }

        if (demSoSachDangMuon(maThe) >= person.getBorrowLimit()) {
            throw new Exception("Thành viên đã mượn quá giới hạn cho phép.");
        }

        loans.add(new Loan(maThe, maItem, LocalDate.now()));
        item.giamSoLuong();

        System.out.println("Mượn tài liệu thành công!");
    }

    public void traSach(String maThe, String maItem) throws Exception {
        for (Loan loan : loans) {
            if (
                loan.getMaThe().equalsIgnoreCase(maThe)
                && loan.getMaItem().equalsIgnoreCase(maItem)
                && loan.chuaTra()
            ) {
                Item item = timItemTheoMa(maItem);

                LocalDate ngayTra = LocalDate.now();
                long soNgayMuon = ChronoUnit.DAYS.between(loan.getNgayMuon(), ngayTra);

                long soNgayQuaHan = soNgayMuon - 7;
                if (soNgayQuaHan < 0) soNgayQuaHan = 0;

                double tienPhat = soNgayQuaHan * item.getLateFeePerDay();

                loan.traSach(ngayTra, tienPhat);
                item.tangSoLuong();

                System.out.printf("Trả tài liệu thành công! Tiền phạt: %.0f VND\n", tienPhat);
                return;
            }
        }

        throw new Exception("Không tìm thấy phiếu mượn phù hợp.");
    }

    public void hienThiItems() {
        if (items.isEmpty()) {
            System.out.println("Danh sách tài liệu rỗng.");
            return;
        }

        for (Item item : items) {
            item.hienThi();
        }
    }

    public void hienThiMembers() {
        if (members.isEmpty()) {
            System.out.println("Danh sách thành viên rỗng.");
            return;
        }

        for (Person p : members) {
            p.hienThi();
        }
    }

    public void hienThiLoans() {
        if (loans.isEmpty()) {
            System.out.println("Chưa có phiếu mượn nào.");
            return;
        }

        for (Loan loan : loans) {
            loan.hienThi();
        }
    }

    @Override
    public List<Item> search(String keyword) {
        List<Item> result = new ArrayList<>();

        for (Item item : items) {
            if (
                item.getMa().equalsIgnoreCase(keyword)
                || item.getTen().toLowerCase().contains(keyword.toLowerCase())
            ) {
                result.add(item);
            }
        }

        return result;
    }

    public void thongKeTop5() {
        Map<String, Integer> map = new HashMap<>();

        for (Loan loan : loans) {
            map.put(loan.getMaItem(), map.getOrDefault(loan.getMaItem(), 0) + 1);
        }

        System.out.println("\n--- TOP 5 TÀI LIỆU ĐƯỢC MƯỢN NHIỀU NHẤT ---");

        map.entrySet()
            .stream()
            .sorted((a, b) -> b.getValue() - a.getValue())
            .limit(5)
            .forEach(e -> System.out.println("Mã tài liệu: " + e.getKey() + " | Lượt mượn: " + e.getValue()));
    }

    @Override
    public void save(String fileName) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileName))) {
            oos.writeObject(items);
            oos.writeObject(members);
            oos.writeObject(loans);
            System.out.println("Đã lưu dữ liệu.");
        } catch (IOException e) {
            System.out.println("Lỗi lưu file: " + e.getMessage());
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public void load(String fileName) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fileName))) {
            items = (List<Item>) ois.readObject();
            members = (List<Person>) ois.readObject();
            loans = (List<Loan>) ois.readObject();
            System.out.println("Đã tải dữ liệu.");
        } catch (Exception e) {
            System.out.println("Chưa có dữ liệu cũ. Tạo dữ liệu mẫu.");
            taoDuLieuMau();
        }
    }
}

// ===== Main =====
public class Main {
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        LibraryManager lib = new LibraryManager();
        lib.load("library.bin");

        while (true) {
            System.out.println("\n===== QUẢN LÝ MƯỢN/TRẢ SÁCH THƯ VIỆN =====");
            System.out.println("1. Thêm sách/tạp chí");
            System.out.println("2. Đăng ký thành viên");
            System.out.println("3. Mượn tài liệu");
            System.out.println("4. Trả tài liệu");
            System.out.println("5. Hiển thị tài liệu");
            System.out.println("6. Hiển thị thành viên");
            System.out.println("7. Hiển thị phiếu mượn");
            System.out.println("8. Tìm kiếm tài liệu");
            System.out.println("9. Thống kê Top 5");
            System.out.println("0. Lưu và thoát");
            System.out.print("Chọn chức năng: ");

            try {
                int choice = Integer.parseInt(sc.nextLine());

                switch (choice) {
                    case 1 -> themTaiLieu(lib);
                    case 2 -> dangKyThanhVien(lib);
                    case 3 -> muonTaiLieu(lib);
                    case 4 -> traTaiLieu(lib);
                    case 5 -> lib.hienThiItems();
                    case 6 -> lib.hienThiMembers();
                    case 7 -> lib.hienThiLoans();
                    case 8 -> timKiem(lib);
                    case 9 -> lib.thongKeTop5();
                    case 0 -> {
                        lib.save("library.bin");
                        System.out.println("Thoát chương trình.");
                        return;
                    }
                    default -> System.out.println("Lựa chọn không hợp lệ.");
                }
            } catch (Exception e) {
                System.out.println("Lỗi: " + e.getMessage());
            }
        }
    }

    public static void themTaiLieu(LibraryManager lib) {
        System.out.print("Loại tài liệu 1.Book 2.Magazine: ");
        int loai = Integer.parseInt(sc.nextLine());

        System.out.print("Mã tài liệu: ");
        String ma = sc.nextLine();

        System.out.print("Tên tài liệu: ");
        String ten = sc.nextLine();

        System.out.print("Tác giả: ");
        String tacGia = sc.nextLine();

        System.out.print("Năm xuất bản: ");
        int namXB = Integer.parseInt(sc.nextLine());

        System.out.print("Số lượng: ");
        int soLuong = Integer.parseInt(sc.nextLine());

        if (loai == 1) {
            lib.themItem(new Book(ma, ten, tacGia, namXB, soLuong));
        } else {
            lib.themItem(new Magazine(ma, ten, tacGia, namXB, soLuong));
        }

        System.out.println("Thêm tài liệu thành công.");
    }

    public static void dangKyThanhVien(LibraryManager lib) {
        System.out.print("Loại thành viên 1.Student 2.Lecturer: ");
        int loai = Integer.parseInt(sc.nextLine());

        System.out.print("Mã thẻ: ");
        String maThe = sc.nextLine();

        System.out.print("Họ tên: ");
        String hoTen = sc.nextLine();

        if (loai == 1) {
            lib.themMember(new Student(maThe, hoTen));
        } else {
            lib.themMember(new Lecturer(maThe, hoTen));
        }

        System.out.println("Đăng ký thành viên thành công.");
    }

    public static void muonTaiLieu(LibraryManager lib) throws Exception {
        System.out.print("Nhập mã thẻ: ");
        String maThe = sc.nextLine();

        System.out.print("Nhập mã tài liệu: ");
        String maItem = sc.nextLine();

        lib.muonSach(maThe, maItem);
    }

    public static void traTaiLieu(LibraryManager lib) throws Exception {
        System.out.print("Nhập mã thẻ: ");
        String maThe = sc.nextLine();

        System.out.print("Nhập mã tài liệu: ");
        String maItem = sc.nextLine();

        lib.traSach(maThe, maItem);
    }

    public static void timKiem(LibraryManager lib) {
        System.out.print("Nhập từ khóa tìm kiếm: ");
        String keyword = sc.nextLine();

        List<Item> result = lib.search(keyword);

        if (result.isEmpty()) {
            System.out.println("Không tìm thấy tài liệu.");
        } else {
            for (Item item : result) {
                item.hienThi();
            }
        }
    }
}