package lk.publicLibrary.lk.Library_Management_System.service.impl;

import lk.publicLibrary.lk.Library_Management_System.dto.MemberDto;
import lk.publicLibrary.lk.Library_Management_System.entity.Member;
import lk.publicLibrary.lk.Library_Management_System.exceptions.ResourceNotFoundException;
import lk.publicLibrary.lk.Library_Management_System.repo.MemberRepo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MemberServiceImplTest {

    @Mock
    private MemberRepo memberRepo;

    @InjectMocks
    private MemberServiceImpl memberService;

    @Test
    void saveMember_shouldSaveMemberSuccessfully() {
        MemberDto memberDto = new MemberDto(
                null,
                "John Doe",
                "john@example.com",
                "0771234567",
                "Colombo",
                true,
                LocalDate.of(2026, 1, 15)
        );

        when(memberRepo.save(any(Member.class)))
                .thenAnswer(invocation -> {
                    Member savedMember = invocation.getArgument(0);
                    savedMember.setId(101);
                    return savedMember;
                });

        MemberDto result = memberService.saveMember(memberDto);

        assertNotNull(result);
        assertEquals(101, result.getId());
        assertEquals("John Doe", result.getName());
        assertEquals("john@example.com", result.getEmail());
        assertEquals("0771234567", result.getPhoneNumber());
        assertEquals("Colombo", result.getAddress());
        assertTrue(result.isActive());
        assertEquals(LocalDate.of(2026, 1, 15), result.getMembershipDate());

        verify(memberRepo).save(any(Member.class));
    }

    @Test
    void getAllMembers_shouldReturnAllMembersSuccessfully() {
        Member member1 = new Member(
                101,
                "John Doe",
                "john@example.com",
                "0771234567",
                "Colombo",
                true,
                LocalDate.of(2026, 1, 15)
        );
        Member member2 = new Member(
                102,
                "Jane Smith",
                "jane@example.com",
                "0719876543",
                "Kandy",
                false,
                LocalDate.of(2025, 11, 20)
        );

        when(memberRepo.findAll()).thenReturn(List.of(member1, member2));

        List<MemberDto> result = memberService.getAllMembers();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(101, result.get(0).getId());
        assertEquals("John Doe", result.get(0).getName());
        assertEquals("john@example.com", result.get(0).getEmail());
        assertEquals(102, result.get(1).getId());
        assertEquals("Jane Smith", result.get(1).getName());
        assertEquals("jane@example.com", result.get(1).getEmail());

        verify(memberRepo).findAll();
    }

    @Test
    void getAllMembers_shouldReturnEmptyList_whenNoMembersExist() {
        when(memberRepo.findAll()).thenReturn(List.of());

        List<MemberDto> result = memberService.getAllMembers();

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(memberRepo).findAll();
    }

    @Test
    void getMemberById_shouldReturnMember_whenMemberExists() {
        Member member = new Member(
                101,
                "John Doe",
                "john@example.com",
                "0771234567",
                "Colombo",
                true,
                LocalDate.of(2026, 1, 15)
        );

        when(memberRepo.findById(101)).thenReturn(Optional.of(member));

        MemberDto result = memberService.getMemberById(101);

        assertNotNull(result);
        assertEquals(101, result.getId());
        assertEquals("John Doe", result.getName());
        assertEquals("john@example.com", result.getEmail());
        assertEquals("0771234567", result.getPhoneNumber());
        assertEquals("Colombo", result.getAddress());
        assertTrue(result.isActive());
        assertEquals(LocalDate.of(2026, 1, 15), result.getMembershipDate());

        verify(memberRepo).findById(101);
    }

    @Test
    void getMemberById_shouldThrowException_whenMemberDoesNotExist() {
        when(memberRepo.findById(999)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> memberService.getMemberById(999)
        );

        assertEquals("Member not found with ID: 999", exception.getMessage());

        verify(memberRepo).findById(999);
    }

    @Test
    void updateMember_shouldUpdateMemberSuccessfully() {
        Member existingMember = new Member(
                101,
                "John Doe",
                "john@example.com",
                "0771234567",
                "Colombo",
                true,
                LocalDate.of(2026, 1, 15)
        );
        MemberDto updatedMemberDto = new MemberDto(
                101,
                "John Doe Updated",
                "john.updated@example.com",
                "0777654321",
                "Galle",
                false,
                LocalDate.of(2026, 2, 20)
        );

        when(memberRepo.findById(101)).thenReturn(Optional.of(existingMember));
        when(memberRepo.save(any(Member.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        MemberDto result = memberService.updateMember(updatedMemberDto);

        assertNotNull(result);
        assertEquals(101, result.getId());
        assertEquals("John Doe Updated", result.getName());
        assertEquals("john.updated@example.com", result.getEmail());
        assertEquals("0777654321", result.getPhoneNumber());
        assertEquals("Galle", result.getAddress());
        assertFalse(result.isActive());
        assertEquals(LocalDate.of(2026, 2, 20), result.getMembershipDate());

        verify(memberRepo).findById(101);
        verify(memberRepo).save(existingMember);
    }

    @Test
    void updateMember_shouldThrowException_whenMemberDoesNotExist() {
        MemberDto updatedMemberDto = new MemberDto(
                999,
                "Invalid Member",
                "invalid@example.com",
                "0770000000",
                "Unknown",
                true,
                LocalDate.of(2026, 1, 1)
        );

        when(memberRepo.findById(999)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> memberService.updateMember(updatedMemberDto)
        );

        assertEquals("Member not found with ID: 999", exception.getMessage());

        verify(memberRepo).findById(999);
        verify(memberRepo, never()).save(any(Member.class));
    }

    @Test
    void deleteMember_shouldDeleteMemberSuccessfully() {
        Member existingMember = new Member(
                101,
                "John Doe",
                "john@example.com",
                "0771234567",
                "Colombo",
                true,
                LocalDate.of(2026, 1, 15)
        );

        when(memberRepo.findById(101)).thenReturn(Optional.of(existingMember));

        MemberDto result = memberService.deleteMember(101);

        assertNotNull(result);
        assertEquals(101, result.getId());
        assertEquals("John Doe", result.getName());
        assertEquals("john@example.com", result.getEmail());
        assertEquals("0771234567", result.getPhoneNumber());
        assertEquals("Colombo", result.getAddress());
        assertTrue(result.isActive());
        assertEquals(LocalDate.of(2026, 1, 15), result.getMembershipDate());

        verify(memberRepo).findById(101);
        verify(memberRepo).delete(existingMember);
    }

    @Test
    void deleteMember_shouldThrowException_whenMemberDoesNotExist() {
        when(memberRepo.findById(999)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> memberService.deleteMember(999)
        );

        assertEquals("Member not found with ID: 999", exception.getMessage());

        verify(memberRepo).findById(999);
        verify(memberRepo, never()).delete(any(Member.class));
    }
}