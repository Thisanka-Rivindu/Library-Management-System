package lk.publicLibrary.lk.Library_Management_System.service.impl;

import lk.publicLibrary.lk.Library_Management_System.dto.MemberDto;
import lk.publicLibrary.lk.Library_Management_System.entity.Book;
import lk.publicLibrary.lk.Library_Management_System.entity.Member;
import lk.publicLibrary.lk.Library_Management_System.exceptions.ResourceNotFoundException;
import lk.publicLibrary.lk.Library_Management_System.repo.MemberRepo;
import lk.publicLibrary.lk.Library_Management_System.service.MemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
@Service
public class MemberServiceImpl implements MemberService {

    private MemberRepo memberRepo;
    @Autowired
    public MemberServiceImpl(MemberRepo memberRepo) {
        this.memberRepo = memberRepo;
    }

    @Override
    public MemberDto saveMember(MemberDto memberDto) {
        // convert memberdto in to memeber entity
        Member savedMember= memberRepo.save(new Member(memberDto.getId(),memberDto.getName(),memberDto.getEmail(),memberDto.getPhoneNumber(),memberDto.getAddress(),memberDto.isActive(),memberDto.getMembershipDate()));
       // convert memeber entity in to memmber dto and return it.
        return new MemberDto(savedMember.getId(),savedMember.getName(),savedMember.getEmail(),savedMember.getPhoneNumber(),savedMember.getAddress(),savedMember.isActive(),savedMember.getMembershipDate());
    };

    @Override
    public MemberDto deleteMember(Integer id) {
        // find member id  to delete
        Member member = memberRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with ID: " + id));
        // convert member entity in to memeber dto

        MemberDto deletedMemeber = new MemberDto(
                member.getId(),
                member.getName(),
                member.getEmail(),
                member.getPhoneNumber(),
                member.getAddress(),
                member.isActive(),
                member.getMembershipDate()
        );
        // delete member from database
        memberRepo.delete(member);
        // return memberdto
        return deletedMemeber;
    }

    @Override
    public MemberDto updateMember(MemberDto memberDto) {
        // find book need to update using find by id
        Member member = memberRepo.findById(memberDto.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with ID: " + memberDto.getId()));
        // update exsiting member using new details

       // member.setId(memberDto.getId());
        member.setName(memberDto.getName());
        member.setEmail(memberDto.getEmail());
        member.setPhoneNumber(memberDto.getPhoneNumber());
        member.setAddress(memberDto.getAddress());
        member.setActive(memberDto.isActive());
        member.setMembershipDate(memberDto.getMembershipDate());

        // update member to database
        Member updatedMember = memberRepo.save(member);
        // convert new updatedMember entity in to memeberdto and return it
        MemberDto updatedMmberDto = new MemberDto(
                updatedMember.getId(),
                updatedMember.getName(),
                updatedMember.getEmail(),
                updatedMember.getPhoneNumber(),
                updatedMember.getAddress(),
                updatedMember.isActive(),
                updatedMember.getMembershipDate()
        );

        return updatedMmberDto;

    }



    @Override
    public List<MemberDto> getAllMembers() {

        // Step 1: Retrieve all members from the database
        List<Member> members = memberRepo.findAll();

        // Step 2: Create an empty list to store MemberDto objects
        List<MemberDto> memberDtos = new ArrayList<>();

        // Step 3: Convert each Member entity into MemberDto
        for (Member member : members) {

            MemberDto memberDto = new MemberDto(
                    member.getId(),
                    member.getName(),
                    member.getEmail(),
                    member.getPhoneNumber(),
                    member.getAddress(),
                    member.isActive(),
                    member.getMembershipDate()
            );

            // Step 4: Add MemberDto to the list
            memberDtos.add(memberDto);
        }

        // Step 5: Return the complete list
        return memberDtos;
    }



    @Override
    public MemberDto getMemberById(Integer id) {

        // Step 1: Find the member using ID
        Member member = memberRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Member not found with ID: " + id
                ));

        // Step 2: Convert Member entity into MemberDto
        MemberDto memberDto = new MemberDto(
                member.getId(),
                member.getName(),
                member.getEmail(),
                member.getPhoneNumber(),
                member.getAddress(),
                member.isActive(),
                member.getMembershipDate()
        );

        // Step 3: Return MemberDto
        return memberDto;
    }

}
