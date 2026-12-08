package lk.publicLibrary.lk.Library_Management_System.controller;

import lk.publicLibrary.lk.Library_Management_System.dto.MemberDto;
import lk.publicLibrary.lk.Library_Management_System.service.MemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/member")
public class MemberController {
    private MemberService memberService;
@Autowired
    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @PostMapping()
    public ResponseEntity<MemberDto> saveMember(@RequestBody MemberDto memberDto)
    {
         MemberDto sveMember = memberService.saveMember(memberDto);
         return new ResponseEntity<>(sveMember, HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MemberDto> deleteMember(@PathVariable Integer id)
    {
                   MemberDto delMember = memberService.deleteMember(id);
                   return new ResponseEntity<>(delMember,HttpStatus.OK);
    }

    @PutMapping("/{id}")

    public ResponseEntity<MemberDto> updateMember(@PathVariable Integer id, @RequestBody MemberDto memberDto)
    {
            memberDto.setId(id);
            MemberDto upMember = memberService.updateMember(memberDto);
           return new ResponseEntity<>(upMember,HttpStatus.OK);
    }

    @GetMapping()
    public ResponseEntity<List<MemberDto>> getAllMembers()
    {
        List<MemberDto> allMembers = memberService.getAllMembers();
        return new ResponseEntity<>(allMembers,HttpStatus.OK);
    }

    @GetMapping("/getMemberById/{id}")

    public ResponseEntity<MemberDto>getMemberById(@PathVariable Integer id)
    {
         MemberDto getMember= memberService.getMemberById(id);
         return new ResponseEntity<>(getMember,HttpStatus.OK);
    }

}
