package com.DiscordBot.KotlinDiscordBot.member.repository

import com.DiscordBot.KotlinDiscordBot.member.data.MemberDto
import com.DiscordBot.KotlinDiscordBot.member.domain.Member
import org.springframework.data.jpa.repository.JpaRepository

/**
 * Discord 사용자 ID로 등록 여부만 확인할 때는 [existsByUserId]를 사용한다.
 * 지갑 조회에 필요한 회원 기본 키는 [findByUserId]가 반환하는 [MemberDto]에서 얻는다.
 */
interface MemberRepository: JpaRepository<Member, Long> {

    // Discord userId로 멤버 존재 여부를 조회하는 Spring Data JPA 파생 쿼리 함수입니다.
    fun existsByUserId(userId: String): Boolean

    // Discord userId로 멤버 DTO를 조회하는 Spring Data JPA 파생 쿼리 함수입니다.
    fun findByUserId(userId: String): MemberDto
}
