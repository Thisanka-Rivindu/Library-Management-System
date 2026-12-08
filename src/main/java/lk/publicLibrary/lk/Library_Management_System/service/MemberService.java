package lk.publicLibrary.lk.Library_Management_System.service;

import lk.publicLibrary.lk.Library_Management_System.dto.MemberDto;

import java.util.List;

public interface MemberService {
    MemberDto saveMember(MemberDto memberDto);
    MemberDto deleteMember(Integer id);
    MemberDto updateMember(MemberDto memberDto);
    List<MemberDto> getAllMembers();
    MemberDto getMemberById(Integer id);
}
