package com.DiscordBot.KotlinDiscordBot.member.service

import com.DiscordBot.KotlinDiscordBot.member.data.MemberCreateDto
import com.DiscordBot.KotlinDiscordBot.member.data.MemberDto
import com.DiscordBot.KotlinDiscordBot.member.domain.Member
import com.DiscordBot.KotlinDiscordBot.member.repository.MemberRepository
import com.DiscordBot.KotlinDiscordBot.money.domain.Wallet
import com.DiscordBot.KotlinDiscordBot.money.repository.WalletRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * 회원 조회는 읽기 전용으로 처리하고 [memberRegistration]은 회원과 기본 지갑을
 * 같은 쓰기 트랜잭션에서 저장한다.
 */
@Service
@Transactional(readOnly = true)
class MemberService(
    private val memberRepository: MemberRepository,
    private val walletRepository: WalletRepository
) {

    private val log = LoggerFactory.getLogger(MemberService::class.java)


    // Discord userId로 등록된 멤버가 있는지 확인하는 함수입니다.
    fun existsMember(userId: String): Boolean {
        return memberRepository.existsByUserId(userId)
    }

    // Discord userId에 해당하는 멤버 정보를 조회하는 함수입니다.
    fun getMember(userId: String): MemberDto {
        val get = memberRepository.findByUserId(userId)
        log.info("getMember() -> ${get}")
        return get
    }


    /**
     * 새 멤버를 등록하고 기본 지갑을 함께 생성하는 함수입니다.
     *
     * @return 사전 조회에서 이미 등록된 계정이면 `null`, 새로 등록하면 저장된 회원 정보
     */
    @Transactional
    fun memberRegistration(memberCreateDto: MemberCreateDto): MemberDto? {
        // 동시에 들어온 요청은 이 검사를 함께 통과할 수 있어 최종 중복 방지는 user_id 고유 제약에 의존한다.
        if (memberRepository.existsByUserId(memberCreateDto.userId)) {
            log.info("memberRegistration() -> null 반환")
            return null
        }
        val member = Member.create(
            username = memberCreateDto.username,
            userId = memberCreateDto.userId,
            nickname = memberCreateDto.nickname
        )
        val savedMember = memberRepository.save(member)
        log.info("memberRegistration() -> $savedMember")

        //멤버의 지갑도 같이 추가
        val wallet = Wallet.createWallet(savedMember)
        val savedWallet = walletRepository.save(wallet)
        log.info("$savedMember 의 wallet 저장")
        return savedMember.toDto()
    }
}
