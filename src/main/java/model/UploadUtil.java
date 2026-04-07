package model;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

// 1. 파일존재확인
// 2. 용량체크
// 3. 파일명 확인
// 4. 확장자 검사
// 5. MIME 타입검사
// 6. 폴더 생성
// 7. 랜덤 파일명 생성
// 8. 경로 공격방지
// 9. 파일 저장
// 10. 파일명 반환
public class UploadUtil {
	private static final long MAX_BYTES = 5 * 1024 * 1024;

    private UploadUtil() {}

    public static String savePostImage(Part part, Path uploadDir) throws IOException {
        if (part == null || part.getSize() <= 0) {
            return null;
        }
        if (part.getSize() > MAX_BYTES) { //2.용량제한
            throw new IOException("Image exceeds 5MB limit.");
        }
        String submitted = part.getSubmittedFileName(); //3.원본파일명(사용자 업로드명)
        if (submitted == null || submitted.isBlank()) {
            return null;
        }
        String ext = safeExtension(submitted); //4.확장자 검사
        if (ext == null) {
            return null;
        }
        String ct = part.getContentType(); //MIME 타입 검사 - 실제 파일 타입을 확인
        if (ct != null && !allowedContentType(ct)) {
            return null;
        }// image/jpeg image/png image/gif

        Files.createDirectories(uploadDir); //6. 폴더생성 - 없으면 자동 생성
        String filename = UUID.randomUUID().toString().replace("-", "") + "." + ext;
        //a8f3d91c2e4b4f7c9a8e3b1c.jpg - 파일명 중복방지 - 보안(원본이름 숨김)
        Path target = uploadDir.resolve(filename).normalize();
        //8. 경로 조작 공격방지
        if (!target.startsWith(uploadDir.normalize())) {
            throw new IOException("Invalid upload path.");
        } //UUID.randomUUID() - 랜덤 파일명
        try (InputStream in = part.getInputStream()) { //파일 저장
            Files.copy(in, target); //실제 파일 복사
        } 
        return filename; //결과 반환
    }

    //파일 삭제 메서드 - 이미지 삭제 기능
    public static void deleteIfExists(Path uploadDir, String filename) {
        if (filename == null || filename.isEmpty()) {
            return;
        }
        if (filename.contains("..") || filename.indexOf('/') >= 0 || filename.indexOf('\\') >= 0) {
            return; //잘못된 파일명 차단 - 경로 공격 방지
        }
        try {
            Path base = uploadDir.normalize();
            Path p = base.resolve(filename).normalize();
            if (p.startsWith(base)) { //업로드 폴더 내부만 삭제가능
                Files.deleteIfExists(p); //삭제실행
            }
        } catch (Exception ignored) {
        }
    }

    private static boolean allowedContentType(String ct) {
        return "image/jpeg".equalsIgnoreCase(ct)
                || "image/png".equalsIgnoreCase(ct)
                || "image/gif".equalsIgnoreCase(ct)
                || "image/webp".equalsIgnoreCase(ct);
    }

    private static String safeExtension(String name) {
        int i = name.lastIndexOf('.');
        if (i < 0 || i >= name.length() - 1) {
            return null;
        }
        String ext = name.substring(i + 1).toLowerCase();
        return switch (ext) {
            case "jpg", "jpeg" -> "jpg";
            case "png" -> "png";
            case "gif" -> "gif";
            case "webp" -> "webp";
            default -> null;
        };
    }
}
