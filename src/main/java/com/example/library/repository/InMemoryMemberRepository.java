package com.example.library.repository;

import com.example.library.model.Member;
import java.util.*;

public class InMemoryMemberRepository implements MemberRepository {
    private final Map<Integer, Member> members = new LinkedHashMap<>();
    private int nextId = 1;

    @Override
    public Member save(Member member) {
        if (member.getId() == 0) {
            member.setId(nextId++);
        }
        members.put(member.getId(), member);
        return member;
    }

    @Override
    public Optional<Member> findById(int id) {
        return Optional.ofNullable(members.get(id));
    }

    @Override
    public List<Member> findAll() {
        return new ArrayList<>(members.values());
    }
}
