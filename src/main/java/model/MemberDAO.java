package model;

import java.sql.*;
import java.util.*;

public class MemberDAO {
	public MemberDTO login(String email, String password) throws Exception {
		Connection conn = DBConnection.getConnection();
		String sql = "select * from member where email =? and password =?";
		PreparedStatement ps = conn.prepareStatement(sql);
		ps.setString(1, email);
		ps.setString(2, password);
		ResultSet rs = ps.executeQuery();
		MemberDTO dto = null;
		if(rs.next()) {
			dto = mapMember(rs);
		}
		DBConnection.close(conn,ps,rs);		
		
		return dto;	
	}
	
	public int join(MemberDTO dto) throws Exception {
		Connection conn = DBConnection.getConnection();
		String sql = "insert into member (email, password, name, nationality, language) values (?,?,?,?,?)";
		PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
		//RETURN_GENERATED_KEYS -> 자동 생성된 ID 가져오기 기능
		
		ps.setString(1, dto.getEmail());
		ps.setString(2, dto.getPassword());
		ps.setString(3, dto.getName());
		ps.setString(4, dto.getNationality());
		ps.setString(5, dto.getLanguage() != null ? dto.getLanguage() : "en");
		//language 값 없으면 기본값 "en"으로 지정
		ps.executeUpdate();
		
		ResultSet rs = ps.getGeneratedKeys();
		int id = rs.next() ? rs.getInt(1) : 0;
		//방금 생성된 회원 ID 가져오기 - 결과가 있으면 id 가져오고 없으면 0 반환
		DBConnection.close(conn, ps, rs);
		
		return id;
	}
	
	public MemberDTO findById(int id) throws Exception {
		Connection conn = DBConnection.getConnection();
		String sql = "select * from member where id=?";
		PreparedStatement ps = conn.prepareStatement(sql);
		ps.setInt(1, id);
		ResultSet rs = ps.executeQuery();
		MemberDTO dto = rs.next() ? mapMember(rs) : null;
		DBConnection.close(conn,ps,rs);
		return dto;
	}
	
	//이메일이 존재하면 true
	public boolean existsEmail(String email) throws Exception{
		Connection conn = DBConnection.getConnection();
		String sql = "select count(*) from member where email=?";
		PreparedStatement ps = conn.prepareStatement(sql);
		ps.setString(1, email);
		ResultSet rs = ps.executeQuery();
		boolean exists = rs.next() && rs.getInt(1) > 0; //0보다 크면 true
		DBConnection.close(conn,ps,rs);
		return exists;
		
	}

	private MemberDTO mapMember(ResultSet rs) throws SQLException {
		MemberDTO dto = new MemberDTO();
		dto.setId(rs.getInt("id"));
		dto.setEmail(rs.getString("email"));
		dto.setPassword(rs.getString("password"));
		dto.setName(rs.getString("name"));
		dto.setNationality(rs.getString("nationality"));
		dto.setLanguage(rs.getString("language"));
		
		return dto;
	}
	
}
