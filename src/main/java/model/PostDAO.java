package model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PostDAO {
	public List<PostDTO> list(int categoryId, int start, int size) throws Exception{
		List<PostDTO> list = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        String sql;
        PreparedStatement ps;
		if(categoryId > 0) { //유효한 카테고리가 있음 - 카테고리를 골랐을때
			sql = """
					select p.*, m.name as member_name, c.name_en as category_name, c.icon as category_icon
					from post p join member m on p.member_id = m.id join category c on p.category_id = c.id
					where p.category_id = ? 
					order by p.created_at desc limit ?, ?
					""";
			ps = conn.prepareStatement(sql);
			ps.setInt(1, categoryId);
			ps.setInt(2, start);
			ps.setInt(3, size);
		}
		//p.* post 테이블의 모든 컬럼 가져옴
		//m.name as member_name 회원이름을 결과컬럼이름인 member_name으로 표시
		//c.name_en as category_name 카테고리 영문 이름을 category_name으로 표시
		//c.icon as category_icon 카테고이 아이콘은 category_icon으로 표시
		//join member m on p.member_id = m.id 글 작성자 회원 한명과 연결
		//join category c on p.catecory_id = c.id 글의 카테고리 id로 카테고리와 연결
		//* 글 + 작성자 이름 + 카테고리 정보를 한번에 가져오는 조회
		//p.category_id = ? 특정 카테고리에 속한 글만 필터링 ?는 나중에 바인딩되는 값(카테고리id)
		//limit ?, ? 첫번째 ? 건너뛸 갯수, 두번째 ? 가져올 행의 갯수
		//Limit 0, 10 - 1페이지부터 10개 같은 페이지 네이션에 쓴다.
		else { //카테고리는 안고르거나 -> 카테고리 조건없이 전체를 최신순으로 , 페이지 단위로 가져오기
			sql = """
					select p.*, m.name as member_name, c.name_en as category_name, c.icon as category_icon
					from post p join member m on p.member_id = m.id join category c on p.category_id = c.id
					order by p.created_at desc limit ?, ?
					""";
			//where 조건 없음, 모든 카테고리글 대상
			ps = conn.prepareStatement(sql);
			ps.setInt(1, start); //건너뛸 행의 수 (0.10.20.30)
			ps.setInt(2, size); //가져올 행 개수 
		}
		ResultSet rs = ps.executeQuery();
		while(rs.next()) {
			list.add(mapPost(rs));
		}
		DBConnection.close(conn,ps,rs);
		return list;
		
	}

	private PostDTO mapPost(ResultSet rs) throws SQLException{
		PostDTO dto = new PostDTO();
        dto.setId(rs.getInt("id"));
        dto.setCategoryId(rs.getInt("category_id"));
        dto.setMemberId(rs.getInt("member_id"));
        dto.setTitle(rs.getString("title"));
        dto.setContent(rs.getString("content"));
        dto.setImageFilename(rs.getString("image_filename"));
        dto.setViewCount(rs.getInt("view_count"));
        dto.setCreatedAt(rs.getTimestamp("created_at"));
        dto.setUpdatedAt(rs.getTimestamp("updated_at"));
        try { dto.setMemberName(rs.getString("member_name")); } catch (Exception e) {}
        try { dto.setCategoryName(rs.getString("category_name")); } catch (Exception e) {}
        try { dto.setCategoryIcon(rs.getString("category_icon")); } catch (Exception e) {}
        return dto;
	}
	
	public int count(int categoryId) throws Exception{
		Connection conn = DBConnection.getConnection();
		String sql = categoryId > 0 ? "select count(*) from post where category_id=?" : 
			"select count(*) from post";
		PreparedStatement ps = conn.prepareStatement(sql);
		if(categoryId > 0) ps.setInt(1, categoryId); //특정 카테고리가 있는 경우만 ?에 값을 넣음
		ResultSet rs = ps.executeQuery();
		int cnt = rs.next() ? rs.getInt(1) : 0;
		DBConnection.close(conn,ps,rs);
		return cnt;
	}
	//>0 특정 카테고리  <= 조건이 없음 - 전체 글의 개수

	public int insert(PostDTO dto) throws Exception {
		Connection conn = DBConnection.getConnection();
        String sql = "INSERT INTO post (category_id, member_id, title, content, image_filename) VALUES (?, ?, ?, ?, ?)";
        PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        ps.setInt(1, dto.getCategoryId());
        ps.setInt(2, dto.getMemberId());
        ps.setString(3, dto.getTitle());
        ps.setString(4, dto.getContent());
        ps.setString(5, dto.getImageFilename());
        ps.executeUpdate();
        ResultSet rs = ps.getGeneratedKeys();
        int id = rs.next() ? rs.getInt(1) : 0;
        DBConnection.close(conn, ps, rs);
        return id;
		
	}
	    public PostDTO findById(int id) throws Exception {
	        Connection conn = DBConnection.getConnection();
	        String sql = "SELECT p.*, m.name as member_name, m.nationality, c.name_en as category_name, c.icon as category_icon " +
	                     "FROM post p JOIN member m ON p.member_id=m.id JOIN category c ON p.category_id=c.id WHERE p.id=?";
	        PreparedStatement ps = conn.prepareStatement(sql);
	        ps.setInt(1, id);
	        ResultSet rs = ps.executeQuery();
	        PostDTO dto = rs.next() ? mapPost(rs) : null;
	        DBConnection.close(conn, ps, rs);
	        return dto;
	    }
	    
	    public void increaseView(int id) throws Exception {
	        Connection conn = DBConnection.getConnection();
	        PreparedStatement ps = conn.prepareStatement("UPDATE post SET view_count=view_count+1 WHERE id=?");
	        ps.setInt(1, id);
	        ps.executeUpdate();
	        DBConnection.close(conn, ps);
	    }

	    public void update(PostDTO dto) throws Exception {
	        Connection conn = DBConnection.getConnection();
	        String sql = "UPDATE post SET title=?, content=?, image_filename=? WHERE id=? AND member_id=?";
	        PreparedStatement ps = conn.prepareStatement(sql);
	        ps.setString(1, dto.getTitle());
	        ps.setString(2, dto.getContent());
	        ps.setString(3, dto.getImageFilename());
	        ps.setInt(4, dto.getId());
	        ps.setInt(5, dto.getMemberId());
	        ps.executeUpdate();
	        DBConnection.close(conn, ps);
	    }

		public void delete(int id, int memberId) throws Exception{
			Connection conn = DBConnection.getConnection();
			String sql = "delete from post where id=? and member_id=?";
			PreparedStatement ps = conn.prepareStatement(sql);
			ps.setInt(1, id);
			ps.setInt(2, memberId);
			ps.executeUpdate();
			DBConnection.close(conn,ps);
			
		}
	}

	

