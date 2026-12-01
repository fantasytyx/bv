package dev.aaa1115910.bv.player.cdn

import kotlin.test.Test
import kotlin.test.assertEquals

class ContainerRecoveryPolicyTest {

    @Test
    fun `steps escalate in order then give up`() {
        val policy = ContainerRecoveryPolicy()
        assertEquals(RecoveryStep.RELOAD_SAME_CDN, policy.next())
        assertEquals(RecoveryStep.NEXT_CDN, policy.next())
        assertEquals(RecoveryStep.GIVE_UP, policy.next())
        assertEquals(RecoveryStep.GIVE_UP, policy.next())
        assertEquals(2, policy.usedCount)
    }

    @Test
    fun `reset restarts the ladder`() {
        val policy = ContainerRecoveryPolicy()
        repeat(2) { policy.next() }
        policy.reset()
        assertEquals(0, policy.usedCount)
        assertEquals(RecoveryStep.RELOAD_SAME_CDN, policy.next())
    }

    @Test
    fun `maxSteps caps how many recoveries are allowed`() {
        val policy = ContainerRecoveryPolicy(maxSteps = 1)
        assertEquals(RecoveryStep.RELOAD_SAME_CDN, policy.next())
        assertEquals(RecoveryStep.GIVE_UP, policy.next())
    }

    @Test
    fun `zero budget gives up immediately`() {
        assertEquals(RecoveryStep.GIVE_UP, ContainerRecoveryPolicy(maxSteps = 0).next())
    }

    @Test
    fun `budget above the ladder length is clamped`() {
        val policy = ContainerRecoveryPolicy(maxSteps = 10)
        repeat(2) { policy.next() }
        assertEquals(RecoveryStep.GIVE_UP, policy.next())
        assertEquals(2, policy.usedCount)
    }
}
