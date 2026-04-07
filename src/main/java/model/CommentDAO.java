package model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CommentDAO {
	
	//특정 게시글(postId)의 댓글 목록을 회원 정보와 함께 가져온다.
	//postId -> DB조회 comment + member join -> Resultset 반복 -> CommentDTO 변환 -> list 담기 -> 리턴
 	public List<CommentDTO> listByPostId(int postId) throws Exception{
		List<CommentDTO> list = new ArrayList<>();
		Connection conn = DBConnection.getConnection();
		String sql = "select c.*, m.name as member_name, m.nationality "
				+ "from comment c "
				+ "join member m on c.member_id = m.id "
				+ "where c.post_id = ? "
				+ "order by c.created_at";
		//c.* 댓글 테이블 모든 컬럼
		//c.member_id = m.id 댓글 작성자 정보 연결
		//c.post_id = ? 특정 게시글 댓글만 조회
		PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, postId);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            list.add(mapComment(rs));
        }
        DBConnection.close(conn, ps, rs);
        return list;
	}
 	
 	public int insert(CommentDTO dto) throws Exception{
 		Connection conn = DBConnection.getConnection();
 		String sql = "insert into comment (post_id, member_id, content) values (?,?,?)";
 		PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
 		ps.setInt(1, dto.getPostId());
 		ps.setInt(2, dto.getMemberId());
 		ps.setString(3, dto.getContent());
 		ps.executeUpdate();
 		ResultSet rs = ps.getGeneratedKeys();
 		int id = rs.next() ? rs.getInt(1) : 0;
 		DBConnection.close(conn,ps,rs);
 		return id;
 	}
 	
    private CommentDTO mapComment(ResultSet rs) throws SQLException {
        CommentDTO dto = new CommentDTO();
        dto.setId(rs.getInt("id"));
        dto.setPostId(rs.getInt("post_id"));
        dto.setMemberId(rs.getInt("member_id"));
        dto.setContent(rs.getString("content"));
        dto.setCreateAt(rs.getTimestamp("created_at"));
        try { dto.setMemberName(rs.getString("member_name")); } catch (Exception e) {}
        try { dto.setNationality(rs.getString("nationality")); } catch (Exception e) {}
        return dto;
    }
}
