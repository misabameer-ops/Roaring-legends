package com.example

import com.example.data.CampaignStoryBank
import com.example.data.CrisisQuestionBank
import com.example.model.CrisisCategory
import com.example.model.WorldMeters
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun questionBank_allQuestionsValid() {
        val questions = CrisisQuestionBank.allQuestions
        assertTrue("Expected at least 30 questions", questions.size >= 30)
        assertEquals("Expected unique question IDs", questions.size, questions.map { it.id }.toSet().size)
        questions.forEach { q ->
            assertEquals("Expected 4 options for ${q.id}", 4, q.options.size)
            assertTrue("Invalid correctIndex for ${q.id}", q.correctIndex in q.options.indices)
            assertTrue("Missing hint for ${q.id}", q.hint.isNotBlank())
            assertTrue("Missing debrief for ${q.id}", q.debrief.isNotBlank())
        }
        CrisisCategory.entries.forEach { cat ->
            assertTrue(
                "Category $cat should have at least 5 questions",
                questions.count { it.category == cat } >= 5,
            )
        }
    }

    @Test
    fun campaigns_allBranchLinksValidAndEndingsReachable() {
        CampaignStoryBank.allCampaigns.forEach { campaign ->
            assertNotNull("Start node missing for ${campaign.id}", campaign.nodes[campaign.startNodeId])
            assertTrue("Campaign ${campaign.id} should have 4 endings", campaign.endings.size == 4)

            campaign.nodes.values.forEach { node ->
                assertTrue("Node ${node.id} must have choices", node.choices.size >= 2)
                node.choices.forEach { choice ->
                    val nextId = choice.nextNodeId
                    if (nextId != null) {
                        val nextNode = campaign.nodes[nextId]
                        assertNotNull("Broken link ${node.id} -> $nextId", nextNode)
                        assertEquals(
                            "Expected act progression from ${node.id} to $nextId",
                            node.actNumber + 1,
                            nextNode!!.actNumber,
                        )
                    } else {
                        assertEquals("Only final act should terminate", node.totalActs, node.actNumber)
                    }
                }
            }
        }
    }

    @Test
    fun operationChokepoint_allFourEndingsResolvable() {
        val c = CampaignStoryBank.operationChokepoint
        val accord = CampaignStoryBank.resolveEnding(c, WorldMeters(80, 75, 85, 70), listOf("COALITION", "ACCORD"))
        val green = CampaignStoryBank.resolveEnding(c, WorldMeters(74, 68, 72, 92), listOf("RAIL", "GREEN_PIVOT"))
        val fortress = CampaignStoryBank.resolveEnding(c, WorldMeters(60, 78, 38, 60), listOf("FORTRESS"))
        val fracture = CampaignStoryBank.resolveEnding(c, WorldMeters(32, 42, 40, 35), listOf("RESERVES", "FRACTURE"))

        assertEquals("END_OC_ACCORD", accord.id)
        assertEquals("END_OC_GREEN", green.id)
        assertEquals("END_OC_FORTRESS", fortress.id)
        assertEquals("END_OC_FRACTURE", fracture.id)
    }

    @Test
    fun protocolZeroDay_allFourEndingsResolvable() {
        val c = CampaignStoryBank.protocolZeroDay
        val compact = CampaignStoryBank.resolveEnding(c, WorldMeters(82, 76, 86, 72), listOf("COMPACT"))
        val resilience = CampaignStoryBank.resolveEnding(c, WorldMeters(80, 72, 78, 92), listOf("MESH"))
        val fortress = CampaignStoryBank.resolveEnding(c, WorldMeters(62, 72, 42, 66), listOf("FIREWALL"))
        val cascade = CampaignStoryBank.resolveEnding(c, WorldMeters(34, 40, 38, 35), listOf("CASCADE"))

        assertEquals("END_PZ_COMPACT", compact.id)
        assertEquals("END_PZ_RESILIENCE", resilience.id)
        assertEquals("END_PZ_FORTRESS", fortress.id)
        assertEquals("END_PZ_CASCADE", cascade.id)
    }
}
