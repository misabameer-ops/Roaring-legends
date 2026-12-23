package com.example.data

import com.example.R
import com.example.model.BranchChoice
import com.example.model.CampaignEnding
import com.example.model.CrisisCampaign
import com.example.model.CrisisCategory
import com.example.model.EndingTone
import com.example.model.MeterDelta
import com.example.model.NarrativeNode
import com.example.model.WorldMeters

object CampaignStoryBank {

    const val CAMPAIGN_CHOKEPOINT_ID = "operation_chokepoint"
    const val CAMPAIGN_ZERODAY_ID = "protocol_zeroday"

    val operationChokepoint: CrisisCampaign by lazy {
        val nodes = mapOf(
            // ================= ACT 1 =================
            "oc_act1_strait" to NarrativeNode(
                id = "oc_act1_strait",
                campaignId = CAMPAIGN_CHOKEPOINT_ID,
                actNumber = 1,
                totalActs = 4,
                category = CrisisCategory.TRADE_ECONOMY,
                codeTag = "ACT I • RED SEA",
                location = "Bab el-Mandeb Strait",
                title = "Maritime Chokepoint Shutdown",
                briefing = "Insurance rates just tripled overnight. Roughly 12% of global seaborne trade normally passes through this corridor. Your first directive reshapes the entire crisis cascade.",
                keyFactBadge = "12% OF GLOBAL TRADE AT RISK",
                triggeredByLabel = null,
                choices = listOf(
                    BranchChoice(
                        id = "oc_1_coalition",
                        label = "Assemble a multilateral escort corridor",
                        subLabel = "Share naval costs & protect commercial transit",
                        isOptimalInsight = true,
                        consequenceTag = "COALITION",
                        consequenceSummary = "Escort convoy launched — insurers demand a sovereign risk treaty next.",
                        intelNote = "Joint escort corridors preserve open-sea norms while lowering war-risk surcharges compared to unilateral action.",
                        meterDelta = MeterDelta(stability = 10, economy = 8, trust = 12, resilience = 2),
                        nextNodeId = "oc_act2_coalition",
                    ),
                    BranchChoice(
                        id = "oc_1_reroute",
                        label = "Mandate Cape of Good Hope rerouting",
                        subLabel = "+10–14 days voyage time, protects crew safety",
                        isOptimalInsight = false,
                        consequenceTag = "BUFFER",
                        consequenceSummary = "Ships diverted south — port congestion & cold-chain delays hit next.",
                        intelNote = "Rerouting keeps crews safer immediately, yet consumes extra bunker fuel and ties up 8–10% of global container capacity.",
                        meterDelta = MeterDelta(stability = 8, economy = -6, trust = 4, resilience = -10),
                        nextNodeId = "oc_act2_congestion",
                    ),
                    BranchChoice(
                        id = "oc_1_rail",
                        label = "Fast-track overland rail & intermodal links",
                        subLabel = "Invest in bypass corridors across partner states",
                        isOptimalInsight = true,
                        consequenceTag = "RAIL",
                        consequenceSummary = "Freight shifted inland — border customs friction erupts next.",
                        intelNote = "Multi-modal bypass corridors take coordination upfront but reduce permanent vulnerability to any single maritime strait.",
                        meterDelta = MeterDelta(stability = 2, economy = 6, trust = 6, resilience = 14),
                        nextNodeId = "oc_act2_rail",
                    ),
                    BranchChoice(
                        id = "oc_1_reserves",
                        label = "Release strategic fuel & diesel reserves",
                        subLabel = "Calm spot markets while awaiting diplomatic clarity",
                        isOptimalInsight = false,
                        consequenceTag = "RESERVES",
                        consequenceSummary = "Prices cool briefly — refinery margins & stock depletion spark panic.",
                        intelNote = "Strategic reserve releases dampen acute spikes temporarily, buying time without resolving underlying transport disruption.",
                        meterDelta = MeterDelta(stability = -4, economy = 10, trust = -6, resilience = -8),
                        nextNodeId = "oc_act2_refinery",
                    ),
                ),
            ),

            // ================= ACT 2A =================
            "oc_act2_coalition" to NarrativeNode(
                id = "oc_act2_coalition",
                campaignId = CAMPAIGN_CHOKEPOINT_ID,
                actNumber = 2,
                totalActs = 4,
                category = CrisisCategory.DIPLOMACY_SECURITY,
                codeTag = "ACT II • INSURANCE",
                location = "London & Geneva",
                title = "Maritime War-Risk Squeeze",
                briefing = "Your naval escorts deterred major strikes, yet private underwriters still hesitate to insure neutral grain and medical hulls without binding transparency rules.",
                keyFactBadge = "INSURANCE SPIKE: +320%",
                triggeredByLabel = "Triggered by: Multilateral Escort Corridor",
                choices = listOf(
                    BranchChoice(
                        id = "oc_2a_pact",
                        label = "Broker a UN-backed Safe Hull Registry",
                        subLabel = "Pair verifiable manifests with public-private reinsurance",
                        isOptimalInsight = true,
                        consequenceTag = "DIPLOMACY",
                        consequenceSummary = "Transparency restored — leads to Emergency Maritime Summit.",
                        intelNote = "Shared verification lowers ambiguity for both coastal states and global insurers.",
                        meterDelta = MeterDelta(stability = 12, economy = 6, trust = 12, resilience = 6),
                        nextNodeId = "oc_act3_diplomacy",
                    ),
                    BranchChoice(
                        id = "oc_2a_national",
                        label = "Backstop domestic flag carriers only",
                        subLabel = "Fast relief for national importers, skips broader allies",
                        isOptimalInsight = false,
                        consequenceTag = "FORTRESS",
                        consequenceSummary = "Allies retaliate with export rules — energy scramble erupts.",
                        intelNote = "National-only subsidies shield home firms briefly while fracturing coalition solidarity.",
                        meterDelta = MeterDelta(stability = -6, economy = 10, trust = -14, resilience = -4),
                        nextNodeId = "oc_act3_energy",
                    ),
                ),
            ),

            // ================= ACT 2B =================
            "oc_act2_congestion" to NarrativeNode(
                id = "oc_act2_congestion",
                campaignId = CAMPAIGN_CHOKEPOINT_ID,
                actNumber = 2,
                totalActs = 4,
                category = CrisisCategory.TRADE_ECONOMY,
                codeTag = "ACT II • PORTS",
                location = "Rotterdam & Durban",
                title = "Cold-Chain & Port Bottleneck",
                briefing = "Longer voyages around Africa pushed dozens of ships into port at the same time. Refrigerated food and medical containers face power plug shortages on the docks.",
                keyFactBadge = "14-DAY ARRIVAL BUNCHING",
                triggeredByLabel = "Triggered by: Cape of Good Hope Rerouting",
                choices = listOf(
                    BranchChoice(
                        id = "oc_2b_triage",
                        label = "Prioritize food, fertilizer & medical berths",
                        subLabel = "Use automated customs triage to clear essentials first",
                        isOptimalInsight = true,
                        consequenceTag = "CORRIDOR",
                        consequenceSummary = "Clinics stabilized — global grain price volatility takes center stage.",
                        intelNote = "Risk-based port triage protects vulnerable supply chains before retail consumer electronics.",
                        meterDelta = MeterDelta(stability = 10, economy = 4, trust = 10, resilience = 8),
                        nextNodeId = "oc_act3_food",
                    ),
                    BranchChoice(
                        id = "oc_2b_bunker",
                        label = "Open emergency high-sulfur bunker fuel depots",
                        subLabel = "Keep delayed ships moving fast at higher emissions cost",
                        isOptimalInsight = false,
                        consequenceTag = "FOSSIL",
                        consequenceSummary = "Transit speeds recover — carbon backlash forces energy pivot.",
                        intelNote = "Speeding ships burns fuel exponentially faster and intensifies climate compliance disputes.",
                        meterDelta = MeterDelta(stability = 2, economy = 8, trust = -6, resilience = -12),
                        nextNodeId = "oc_act3_energy",
                    ),
                ),
            ),

            // ================= ACT 2C =================
            "oc_act2_rail" to NarrativeNode(
                id = "oc_act2_rail",
                campaignId = CAMPAIGN_CHOKEPOINT_ID,
                actNumber = 2,
                totalActs = 4,
                category = CrisisCategory.DIPLOMACY_SECURITY,
                codeTag = "ACT II • OVERLAND",
                location = "Middle Corridor",
                title = "Cross-Border Rail Friction",
                briefing = "Container trains diverted overland hit mismatched track gauges and 48-hour paper customs backlogs. Regional economies debate who bears upgrade expenses.",
                keyFactBadge = "48 HR BORDER DELAYS",
                triggeredByLabel = "Triggered by: Fast-Track Overland Rail",
                choices = listOf(
                    BranchChoice(
                        id = "oc_2c_digital",
                        label = "Deploy shared digital customs & e-manifests",
                        subLabel = "Cuts wait times dramatically without new concrete",
                        isOptimalInsight = true,
                        consequenceTag = "DIPLOMACY",
                        consequenceSummary = "Paperwork slashed — sets up G20 Corridor Pact negotiations.",
                        intelNote = "Soft infrastructure (digital customs & unified tariffs) often doubles corridor throughput faster than laying track.",
                        meterDelta = MeterDelta(stability = 10, economy = 10, trust = 10, resilience = 10),
                        nextNodeId = "oc_act3_diplomacy",
                    ),
                    BranchChoice(
                        id = "oc_2c_grain",
                        label = "Convert excess cars to bulk grain express",
                        subLabel = "Rush wheat to import-dependent MENA economies",
                        isOptimalInsight = false,
                        consequenceTag = "CORRIDOR",
                        consequenceSummary = "Wheat arrives early — fertilizer market shock hits next.",
                        intelNote = "Emergency grain reallocation eases hunger risks immediately while squeezing industrial cargo schedules.",
                        meterDelta = MeterDelta(stability = 8, economy = -4, trust = 12, resilience = 4),
                        nextNodeId = "oc_act3_food",
                    ),
                ),
            ),

            // ================= ACT 2D =================
            "oc_act2_refinery" to NarrativeNode(
                id = "oc_act2_refinery",
                campaignId = CAMPAIGN_CHOKEPOINT_ID,
                actNumber = 2,
                totalActs = 4,
                category = CrisisCategory.ENERGY_GRID,
                codeTag = "ACT II • FUEL SHOCK",
                location = "Global Refining Hubs",
                title = "Refinery Squeeze & Volatility",
                briefing = "Because strategic reserves only buy weeks, traders bet on a steeper diesel shortage next quarter. Grids in importing nations face soaring generation costs.",
                keyFactBadge = "INVENTORY: 18 DAYS LEFT",
                triggeredByLabel = "Triggered by: Strategic Reserve Release",
                choices = listOf(
                    BranchChoice(
                        id = "oc_2d_storage",
                        label = "Trigger fast-track solar + LFP battery auctions",
                        subLabel = "Permanently shave peak oil/gas demand from grids",
                        isOptimalInsight = true,
                        consequenceTag = "GREEN_PIVOT",
                        consequenceSummary = "Clean buildout surges — critical mineral squeeze emerges next.",
                        intelNote = "Grid-scale storage cuts peak fuel consumption permanently instead of cycling repeated bailouts.",
                        meterDelta = MeterDelta(stability = 6, economy = 2, trust = 6, resilience = 16),
                        nextNodeId = "oc_act3_energy",
                    ),
                    BranchChoice(
                        id = "oc_2d_pact",
                        label = "Negotiate temporary producer-consumer output caps",
                        subLabel = "Stabilize crude range through emergency diplomacy",
                        isOptimalInsight = false,
                        consequenceTag = "FORTRESS",
                        consequenceSummary = "Market calm bought — sets up tense G20 Reserve Summit.",
                        intelNote = "Coordinated diplomacy can calm panic pricing, though geopolitical leverage shifts sharply toward producers.",
                        meterDelta = MeterDelta(stability = 4, economy = 6, trust = -4, resilience = -6),
                        nextNodeId = "oc_act3_diplomacy",
                    ),
                ),
            ),

            // ================= ACT 3A =================
            "oc_act3_diplomacy" to NarrativeNode(
                id = "oc_act3_diplomacy",
                campaignId = CAMPAIGN_CHOKEPOINT_ID,
                actNumber = 3,
                totalActs = 4,
                category = CrisisCategory.DIPLOMACY_SECURITY,
                codeTag = "ACT III • SUMMIT",
                location = "G20 Emergency Table",
                title = "Competing Maritime Doctrines",
                briefing = "Rival blocs now agree trade must flow, but disagree sharply: should the world build a neutral permanent transit fund or split into regional security zones?",
                keyFactBadge = "22 NATIONS NEGOTIATING",
                triggeredByLabel = "Triggered by: Diplomatic & Customs Pathway",
                choices = listOf(
                    BranchChoice(
                        id = "oc_3a_neutral",
                        label = "Back a neutral multilateral transit charter",
                        subLabel = "Bind maritime safety to food & medicine immunity",
                        isOptimalInsight = true,
                        consequenceTag = "ACCORD",
                        consequenceSummary = "Final treaty vote unlocked — destiny of global shipping awaits.",
                        intelNote = "Neutral humanitarian corridors keep coalition consensus broad across both developed and emerging states.",
                        meterDelta = MeterDelta(stability = 12, economy = 6, trust = 14, resilience = 8),
                        nextNodeId = "oc_act4_summit",
                    ),
                    BranchChoice(
                        id = "oc_3a_blocs",
                        label = "Pivot to friend-shoring security alliances",
                        subLabel = "Concentrate protection among aligned trading hubs",
                        isOptimalInsight = false,
                        consequenceTag = "FORTRESS",
                        consequenceSummary = "Allies aligned, rivals split — triggers clean-grid independence race.",
                        intelNote = "Friend-shoring lowers exposure to rivals but raises duplicate infrastructure costs globally.",
                        meterDelta = MeterDelta(stability = -4, economy = 10, trust = -12, resilience = 2),
                        nextNodeId = "oc_act4_grid",
                    ),
                ),
            ),

            // ================= ACT 3B =================
            "oc_act3_energy" to NarrativeNode(
                id = "oc_act3_energy",
                campaignId = CAMPAIGN_CHOKEPOINT_ID,
                actNumber = 3,
                totalActs = 4,
                category = CrisisCategory.ENERGY_GRID,
                codeTag = "ACT III • MINERALS",
                location = "Global Battery Belt",
                title = "Critical Mineral Bottleneck",
                briefing = "Rapid energy pivot pledges collided with concentrated lithium and cobalt refining. Battery lead times stretched while ports remain volatile.",
                keyFactBadge = "70% COBALT FROM 1 NATION",
                triggeredByLabel = "Triggered by: Energy & Fleet Fuel Escalation",
                choices = listOf(
                    BranchChoice(
                        id = "oc_3b_lfp",
                        label = "Standardize on cobalt-free LFP & battery recycling",
                        subLabel = "Lower supply-chain risk & domestic mineral dependence",
                        isOptimalInsight = true,
                        consequenceTag = "GREEN_PIVOT",
                        consequenceSummary = "Breakthrough resilience — unlocks final Clean Shipping Mandate.",
                        intelNote = "LFP chemistry avoids scarce cobalt entirely, trading slightly lower density for durability and lower cost.",
                        meterDelta = MeterDelta(stability = 8, economy = 8, trust = 6, resilience = 16),
                        nextNodeId = "oc_act4_grid",
                    ),
                    BranchChoice(
                        id = "oc_3b_stockpile",
                        label = "Outbid competitors to stockpile refined ores",
                        subLabel = "Secures domestic factories but spikes prices abroad",
                        isOptimalInsight = false,
                        consequenceTag = "FORTRESS",
                        consequenceSummary = "Domestic output safe — developing nations call emergency summit.",
                        intelNote = "Hoarding strategic minerals deepens price shocks for lower-income nations trying to electrify.",
                        meterDelta = MeterDelta(stability = -6, economy = 12, trust = -14, resilience = -4),
                        nextNodeId = "oc_act4_summit",
                    ),
                ),
            ),

            // ================= ACT 3C =================
            "oc_act3_food" to NarrativeNode(
                id = "oc_act3_food",
                campaignId = CAMPAIGN_CHOKEPOINT_ID,
                actNumber = 3,
                totalActs = 4,
                category = CrisisCategory.CLIMATE_WATER,
                codeTag = "ACT III • FOOD SHOCK",
                location = "Black Sea & MENA",
                title = "Fertilizer & Grain Price Wave",
                briefing = "With transit delays compounding a regional drought, low-income households face 40–60% of income going to basic staples. Social tension is climbing.",
                keyFactBadge = "STAPLE PRICES +24%",
                triggeredByLabel = "Triggered by: Cold-Chain & Grain Rerouting",
                choices = listOf(
                    BranchChoice(
                        id = "oc_3c_reserve",
                        label = "Coordinate regional grain buffers & tariff pauses",
                        subLabel = "Keep export gates open and prevent panic hoarding",
                        isOptimalInsight = true,
                        consequenceTag = "ACCORD",
                        consequenceSummary = "Panic prevented — opens path to Global Transit Treaty.",
                        intelNote = "Unilateral food export bans historically double global price spikes; transparency cools speculation.",
                        meterDelta = MeterDelta(stability = 12, economy = 4, trust = 14, resilience = 10),
                        nextNodeId = "oc_act4_summit",
                    ),
                    BranchChoice(
                        id = "oc_3c_exportban",
                        label = "Enforce domestic grain export restrictions",
                        subLabel = "Shield home consumers while cutting global supply",
                        isOptimalInsight = false,
                        consequenceTag = "FRACTURE",
                        consequenceSummary = "Prices spike abroad — pushes urgent domestic resilience vote.",
                        intelNote = "Export bans deliver fleeting local relief while triggering retaliatory curbs across food importers.",
                        meterDelta = MeterDelta(stability = -10, economy = 4, trust = -16, resilience = -6),
                        nextNodeId = "oc_act4_grid",
                    ),
                ),
            ),

            // ================= ACT 4A (FINAL) =================
            "oc_act4_summit" to NarrativeNode(
                id = "oc_act4_summit",
                campaignId = CAMPAIGN_CHOKEPOINT_ID,
                actNumber = 4,
                totalActs = 4,
                category = CrisisCategory.DIPLOMACY_SECURITY,
                codeTag = "ACT IV • ENDGAME",
                location = "Global Maritime Summit",
                title = "The Final Transit Compact",
                briefing = "One decisive signature closes Operation Chokepoint. Will you lock in shared global rules, double down on clean self-reliance, or enforce national stockpiles?",
                keyFactBadge = "FINAL DECISION • RESHAPES ENDING",
                triggeredByLabel = "Triggered by: Prior Coalition & Trade Choices",
                choices = listOf(
                    BranchChoice(
                        id = "oc_4a_accord",
                        label = "Ratify open neutral corridors + crisis insurance pool",
                        subLabel = "Permanent peace-time safety valve for global trade",
                        isOptimalInsight = true,
                        consequenceTag = "ACCORD",
                        consequenceSummary = "Global trade routes reopen under transparent shared safeguards.",
                        intelNote = "Institutionalizing pooled crisis insurance prepares the world before the next chokepoint event hits.",
                        meterDelta = MeterDelta(stability = 12, economy = 8, trust = 14, resilience = 8),
                        nextNodeId = null,
                    ),
                    BranchChoice(
                        id = "oc_4a_green",
                        label = "Tie trade tariffs to zero-carbon corridor upgrades",
                        subLabel = "Channel port revenue into electric freight & solar hubs",
                        isOptimalInsight = true,
                        consequenceTag = "GREEN_PIVOT",
                        consequenceSummary = "Shipping decarbonizes rapidly despite higher near-term fees.",
                        intelNote = "Using crisis recovery windows to upgrade infrastructure yields decades of resilience against fuel shocks.",
                        meterDelta = MeterDelta(stability = 6, economy = 4, trust = 8, resilience = 18),
                        nextNodeId = null,
                    ),
                    BranchChoice(
                        id = "oc_4a_fortress",
                        label = "Walk away and fund bilateral security enclaves",
                        subLabel = "Keep maximum sovereignty at the cost of global trust",
                        isOptimalInsight = false,
                        consequenceTag = "FORTRESS",
                        consequenceSummary = "Blocs harden permanently; shipping becomes costlier and slower.",
                        intelNote = "Fragmented spheres keep strategic leverage close at home while elevating long-term global volatility.",
                        meterDelta = MeterDelta(stability = -8, economy = 8, trust = -16, resilience = -6),
                        nextNodeId = null,
                    ),
                ),
            ),

            // ================= ACT 4B (FINAL) =================
            "oc_act4_grid" to NarrativeNode(
                id = "oc_act4_grid",
                campaignId = CAMPAIGN_CHOKEPOINT_ID,
                actNumber = 4,
                totalActs = 4,
                category = CrisisCategory.ENERGY_GRID,
                codeTag = "ACT IV • ENDGAME",
                location = "International Energy Forum",
                title = "Post-Crisis Industrial Mandate",
                briefing = "The shipping shock revealed how tightly energy, minerals, and food interconnect. Choose the structural blueprint for the next decade.",
                keyFactBadge = "FINAL DECISION • RESHAPES ENDING",
                triggeredByLabel = "Triggered by: Mineral & Resilience Pathway",
                choices = listOf(
                    BranchChoice(
                        id = "oc_4b_green",
                        label = "Launch global green shipping & grid-battery alliance",
                        subLabel = "Pool open LFP patents, port charging, and clean ammonia",
                        isOptimalInsight = true,
                        consequenceTag = "GREEN_PIVOT",
                        consequenceSummary = "Crisis sparks an era of cleaner, shock-proof trade logistics.",
                        intelNote = "Shared clean-energy infrastructure slashes vulnerability to oil chokepoints simultaneously.",
                        meterDelta = MeterDelta(stability = 10, economy = 6, trust = 10, resilience = 18),
                        nextNodeId = null,
                    ),
                    BranchChoice(
                        id = "oc_4b_fortress",
                        label = "Mandate domestic reshoring & strategic stockpiles",
                        subLabel = "Maximize autonomy regardless of higher consumer costs",
                        isOptimalInsight = false,
                        consequenceTag = "FORTRESS",
                        consequenceSummary = "National vaults are full, yet global trade cooperation fractures.",
                        intelNote = "Full autonomy shields against embargoes but sacrifices economies of scale and diplomatic goodwill.",
                        meterDelta = MeterDelta(stability = 2, economy = 10, trust = -14, resilience = 4),
                        nextNodeId = null,
                    ),
                    BranchChoice(
                        id = "oc_4b_stall",
                        label = "Delay reform until freight prices normalize naturally",
                        subLabel = "Avoids upfront spending while risking repeat shocks",
                        isOptimalInsight = false,
                        consequenceTag = "FRACTURE",
                        consequenceSummary = "Underlying bottlenecks remain exposed to the next disruption.",
                        intelNote = "Deferring infrastructure upgrades during calm intervals guarantees higher crisis losses next time.",
                        meterDelta = MeterDelta(stability = -14, economy = -10, trust = -10, resilience = -12),
                        nextNodeId = null,
                    ),
                ),
            ),
        )

        val endings = listOf(
            CampaignEnding(
                id = "END_OC_ACCORD",
                campaignId = CAMPAIGN_CHOKEPOINT_ID,
                title = "The Resilient Accord",
                archetype = "ARCHITECT OF STABILITY",
                tone = EndingTone.TRIUMPH,
                epilogue = "Your diplomatic guardrails held under pressure. Neutral maritime corridors, transparent grain manifests, and pooled risk insurance reopened global lanes without sparking wider conflict.",
                worldOutlook = "Freight costs normalize within two quarters, food inflation eases in vulnerable regions, and a permanent crisis desk coordinates future chokepoints.",
                requiredTagHint = "Prioritize multilateral coalitions, open corridors & high Trust",
            ),
            CampaignEnding(
                id = "END_OC_GREEN",
                campaignId = CAMPAIGN_CHOKEPOINT_ID,
                title = "The Green Pivot",
                archetype = "SYSTEMS TRANSFORMER",
                tone = EndingTone.TRANSFORMATION,
                epilogue = "Rather than patching yesterday's fossil arteries, you steered the crisis into accelerated transformation. Overland rail, cobalt-free batteries, and clean-energy ports reshaped global resilience.",
                worldOutlook = "Near-term transition costs stung briefly, yet nations emerge sharply less vulnerable to oil-strait volatility and extreme-weather disruptions.",
                requiredTagHint = "Invest in rail, clean storage & high Resilience",
            ),
            CampaignEnding(
                id = "END_OC_FORTRESS",
                campaignId = CAMPAIGN_CHOKEPOINT_ID,
                title = "The Fortress Economy",
                archetype = "STRATEGIC REALIST",
                tone = EndingTone.PRAGMATIC,
                epilogue = "Your vaults are stocked and allied supply lines are shielded—but trust between global blocs hardened. Trade survives inside narrower, pricier corridors backed by national guarantees.",
                worldOutlook = "Critical sectors stay insulated during shocks, while developing nations absorb steeper borrowing and freight expenses outside major blocs.",
                requiredTagHint = "Favor domestic stockpiles, friend-shoring & Economy over Trust",
            ),
            CampaignEnding(
                id = "END_OC_FRACTURE",
                campaignId = CAMPAIGN_CHOKEPOINT_ID,
                title = "The Fractured System",
                archetype = "CRISIS CONTAINMENT",
                tone = EndingTone.CRITICAL,
                epilogue = "Short-term patches bought temporary quiet, leaving chokepoints, refineries, and grain corridors exposed. Compounding bottlenecks ripple into prolonged inflation and strained diplomacy.",
                worldOutlook = "Global leaders now face higher costs to rebuild the trust and infrastructure that proactive action could have secured earlier.",
                requiredTagHint = "Triggered when Stability drops or reforms are delayed",
            ),
        )

        CrisisCampaign(
            id = CAMPAIGN_CHOKEPOINT_ID,
            title = "Operation Chokepoint",
            codeName = "CAMPAIGN 01",
            tagline = "A Red Sea disruption cascades through ports, energy, and food. Every choice steers the next crisis.",
            actsCount = 4,
            endingsCount = endings.size,
            primaryCategory = CrisisCategory.TRADE_ECONOMY,
            imageRes = R.drawable.img_theater_trade_1798003277033,
            startNodeId = "oc_act1_strait",
            nodes = nodes,
            endings = endings,
        )
    }

    val protocolZeroDay: CrisisCampaign by lazy {
        val nodes = mapOf(
            // ================= ACT 1 =================
            "pz_act1_cable" to NarrativeNode(
                id = "pz_act1_cable",
                campaignId = CAMPAIGN_ZERODAY_ID,
                actNumber = 1,
                totalActs = 4,
                category = CrisisCategory.CYBER_AI,
                codeTag = "ACT I • BACKBONE",
                location = "North Atlantic Seabed",
                title = "Subsea Cable Triple Fault",
                briefing = "Three major fiber cables carrying over 95% of intercontinental financial and cloud data suddenly drop offline. Simultaneously, unverified clips spark bank-run rumors.",
                keyFactBadge = "95%+ DATA TRAVELS SUBSEA",
                triggeredByLabel = null,
                choices = listOf(
                    BranchChoice(
                        id = "pz_1_sat",
                        label = "Reroute critical traffic via LEO satellite & mirror nodes",
                        subLabel = "Buys repair time while protecting settlement links",
                        isOptimalInsight = true,
                        consequenceTag = "RESILIENCE",
                        consequenceSummary = "Core payments stay live — satellite bandwidth triage erupts next.",
                        intelNote = "Satellites cannot replace all fiber volume, yet they can safeguard low-bandwidth banking and emergency traffic.",
                        meterDelta = MeterDelta(stability = 10, economy = 6, trust = 8, resilience = 12),
                        nextNodeId = "pz_act2_sat",
                    ),
                    BranchChoice(
                        id = "pz_1_isolate",
                        label = "Sever affected utility gateways until forensics finish",
                        subLabel = "Stops lateral spread at the cost of regional outages",
                        isOptimalInsight = false,
                        consequenceTag = "FIREWALL",
                        consequenceSummary = "Spread halted — ransomware threat hits power-grid control next.",
                        intelNote = "Air-gapping slows cascading cyber intrusions immediately, yet prolongs local downtime and confusion.",
                        meterDelta = MeterDelta(stability = -4, economy = -6, trust = 2, resilience = 10),
                        nextNodeId = "pz_act2_grid",
                    ),
                    BranchChoice(
                        id = "pz_1_truth",
                        label = "Deploy C2PA provenance alerts with major newsrooms",
                        subLabel = "Counter viral deepfake bank-run rumors transparently",
                        isOptimalInsight = true,
                        consequenceTag = "TRANSPARENCY",
                        consequenceSummary = "Rumors blunted — coordinated deepfake storm hits markets next.",
                        intelNote = "Cryptographic media provenance gives journalists and platforms a fast, auditable signal amid rumor spikes.",
                        meterDelta = MeterDelta(stability = 8, economy = 4, trust = 14, resilience = 6),
                        nextNodeId = "pz_act2_deepfake",
                    ),
                ),
            ),

            // ================= ACT 2A =================
            "pz_act2_sat" to NarrativeNode(
                id = "pz_act2_sat",
                campaignId = CAMPAIGN_ZERODAY_ID,
                actNumber = 2,
                totalActs = 4,
                category = CrisisCategory.DIPLOMACY_SECURITY,
                codeTag = "ACT II • ORBIT",
                location = "Low Earth Orbit",
                title = "Satellite Surge & Congestion",
                briefing = "Emergency rerouting flooded orbital constellations. Operators report rising collision-avoidance maneuvers and demand urgent international bandwidth rules.",
                keyFactBadge = "28,000 KM/H DEBRIS RISK",
                triggeredByLabel = "Triggered by: LEO Satellite Rerouting",
                choices = listOf(
                    BranchChoice(
                        id = "pz_2a_share",
                        label = "Open neutral debris-tracking & priority-link pool",
                        subLabel = "Share orbital telemetry to protect hospitals and grids",
                        isOptimalInsight = true,
                        consequenceTag = "COMPACT",
                        consequenceSummary = "Space ops stabilized — advances to Global Red-Line Accord.",
                        intelNote = "Transparent space situational awareness prevents Kessler-style miscalculations during traffic spikes.",
                        meterDelta = MeterDelta(stability = 10, economy = 6, trust = 12, resilience = 10),
                        nextNodeId = "pz_act3_accord",
                    ),
                    BranchChoice(
                        id = "pz_2a_domestic",
                        label = "Lock satellite spectrum for domestic agencies only",
                        subLabel = "Secures national links while isolating allied traffic",
                        isOptimalInsight = false,
                        consequenceTag = "FIREWALL",
                        consequenceSummary = "Allies retaliate with data curbs — triggers Sovereign Firewall act.",
                        intelNote = "Hoarding spectrum keeps local agencies online while undermining mutual emergency aid.",
                        meterDelta = MeterDelta(stability = -4, economy = 8, trust = -12, resilience = 2),
                        nextNodeId = "pz_act3_firewall",
                    ),
                ),
            ),

            // ================= ACT 2B =================
            "pz_act2_grid" to NarrativeNode(
                id = "pz_act2_grid",
                campaignId = CAMPAIGN_ZERODAY_ID,
                actNumber = 2,
                totalActs = 4,
                category = CrisisCategory.ENERGY_GRID,
                codeTag = "ACT II • GRID",
                location = "Regional Power Operators",
                title = "Grid Control Ransomware Alert",
                briefing = "While repair ships sail out, an opportunistic crew targets regional substations demanding payment before peak evening demand hits.",
                keyFactBadge = "OFFLINE BACKUPS CRITICAL",
                triggeredByLabel = "Triggered by: Utility Gateway Isolation",
                choices = listOf(
                    BranchChoice(
                        id = "pz_2b_backup",
                        label = "Restore from air-gapped immutable backups + manual ops",
                        subLabel = "Refuse extortion and keep lights on via islanded batteries",
                        isOptimalInsight = true,
                        consequenceTag = "MESH",
                        consequenceSummary = "Extortion defeated — unlocks Decentralized Resilience vote.",
                        intelNote = "Immutable offline backups plus grid-forming battery storage render ransomware far less disruptive.",
                        meterDelta = MeterDelta(stability = 12, economy = 4, trust = 10, resilience = 14),
                        nextNodeId = "pz_act3_mesh",
                    ),
                    BranchChoice(
                        id = "pz_2b_pay",
                        label = "Authorize quiet ransom settlement to save hours",
                        subLabel = "Risk funding future attacks to avoid political backlash",
                        isOptimalInsight = false,
                        consequenceTag = "CASCADE",
                        consequenceSummary = "Copycat groups surge — forces harsh Sovereign Firewall debate.",
                        intelNote = "Paying extortion rarely guarantees clean decryption and strongly incentivizes repeat attacks on hospitals and grids.",
                        meterDelta = MeterDelta(stability = -12, economy = -8, trust = -14, resilience = -10),
                        nextNodeId = "pz_act3_firewall",
                    ),
                ),
            ),

            // ================= ACT 2C =================
            "pz_act2_deepfake" to NarrativeNode(
                id = "pz_act2_deepfake",
                campaignId = CAMPAIGN_ZERODAY_ID,
                actNumber = 2,
                totalActs = 4,
                category = CrisisCategory.CYBER_AI,
                codeTag = "ACT II • INFO WAR",
                location = "Global Financial Feeds",
                title = "Coordinated Deepfake Market Panic",
                briefing = "Synthetic voice clips of central bank officials flood social feeds, driving algorithmic trading sell-offs across three continents.",
                keyFactBadge = "C2PA VERIFICATION TESTED",
                triggeredByLabel = "Triggered by: Newsroom Provenance Alerts",
                choices = listOf(
                    BranchChoice(
                        id = "pz_2c_verify",
                        label = "Activate verified central-bank cryptographic feeds",
                        subLabel = "Let markets auto-reject unsigned audio alerts",
                        isOptimalInsight = true,
                        consequenceTag = "COMPACT",
                        consequenceSummary = "Panic halted — propels Global AI & Cyber Red-Line Accord.",
                        intelNote = "Signed machine-readable channels stop algorithmic panic loops before rumor snowballs.",
                        meterDelta = MeterDelta(stability = 10, economy = 10, trust = 12, resilience = 8),
                        nextNodeId = "pz_act3_accord",
                    ),
                    BranchChoice(
                        id = "pz_2c_mesh",
                        label = "Open public audit logs & decentralized civic news mirrors",
                        subLabel = "Empower citizens directly to check raw primary sources",
                        isOptimalInsight = true,
                        consequenceTag = "MESH",
                        consequenceSummary = "Civic trust climbs — shifts focus to Open Resilience infrastructure.",
                        intelNote = "Transparent primary-source verification inoculates audiences faster than delayed takedowns.",
                        meterDelta = MeterDelta(stability = 8, economy = 4, trust = 16, resilience = 12),
                        nextNodeId = "pz_act3_mesh",
                    ),
                ),
            ),

            // ================= ACT 3A =================
            "pz_act3_accord" to NarrativeNode(
                id = "pz_act3_accord",
                campaignId = CAMPAIGN_ZERODAY_ID,
                actNumber = 3,
                totalActs = 4,
                category = CrisisCategory.CYBER_AI,
                codeTag = "ACT III • RED LINES",
                location = "Geneva Cyber Forum",
                title = "AI & Critical Infrastructure Treaty",
                briefing = "Repair vessels have restored two cables. World powers debate an enduring pact banning attacks on subsea cables, hospitals, and power-grid AI controllers.",
                keyFactBadge = "GLOBAL STANDARDS VOTE",
                triggeredByLabel = "Triggered by: Coordinated Transparency & Orbit Sharing",
                choices = listOf(
                    BranchChoice(
                        id = "pz_3a_sign",
                        label = "Pair risk-tiered AI rules with mutual attribution labs",
                        subLabel = "Independent audits protect both safety and innovation",
                        isOptimalInsight = true,
                        consequenceTag = "COMPACT",
                        consequenceSummary = "Major powers engage — advances to Final Global Compact.",
                        intelNote = "Tiered oversight targets extreme infrastructure risks without halting low-risk research.",
                        meterDelta = MeterDelta(stability = 12, economy = 8, trust = 14, resilience = 10),
                        nextNodeId = "pz_act4_compact",
                    ),
                    BranchChoice(
                        id = "pz_3a_postquantum",
                        label = "Prioritize mandatory post-quantum encryption upgrades",
                        subLabel = "Defend against 'Harvest Now, Decrypt Later' threats",
                        isOptimalInsight = true,
                        consequenceTag = "MESH",
                        consequenceSummary = "Banking & grid links hardened — Zero-Trust Cutover ahead.",
                        intelNote = "Migrating early to PQC algorithms shields decades of sensitive records from future quantum threats.",
                        meterDelta = MeterDelta(stability = 10, economy = 4, trust = 8, resilience = 14),
                        nextNodeId = "pz_act4_defense",
                    ),
                ),
            ),

            // ================= ACT 3B =================
            "pz_act3_firewall" to NarrativeNode(
                id = "pz_act3_firewall",
                campaignId = CAMPAIGN_ZERODAY_ID,
                actNumber = 3,
                totalActs = 4,
                category = CrisisCategory.CYBER_AI,
                codeTag = "ACT III • SPLINTERNET",
                location = "National Cyber Commands",
                title = "Data Localization Push",
                briefing = "Mistrust over the outage pushed legislatures to demand all financial data and AI models stay strictly inside national borders.",
                keyFactBadge = "FRAGMENTATION WARNING",
                triggeredByLabel = "Triggered by: Isolation & Spectrum Restrictions",
                choices = listOf(
                    BranchChoice(
                        id = "pz_3b_bridge",
                        label = "Create audited 'trust corridors' between allied clouds",
                        subLabel = "Balance sovereignty with cross-border incident response",
                        isOptimalInsight = true,
                        consequenceTag = "COMPACT",
                        consequenceSummary = "Splintering softened — leads to Final Global Compact.",
                        intelNote = "Federated sharing allows real-time threat intelligence without surrendering domestic oversight.",
                        meterDelta = MeterDelta(stability = 8, economy = 6, trust = 10, resilience = 8),
                        nextNodeId = "pz_act4_compact",
                    ),
                    BranchChoice(
                        id = "pz_3b_lockdown",
                        label = "Enforce strict domestic-only sovereign firewalls",
                        subLabel = "Harden perimeter while slowing global research & repair",
                        isOptimalInsight = false,
                        consequenceTag = "FIREWALL",
                        consequenceSummary = "Borders lock tight — triggers hard Zero-Trust Cutover.",
                        intelNote = "Strict data silos can raise defensive friction for international cybercrime investigations.",
                        meterDelta = MeterDelta(stability = 2, economy = 6, trust = -14, resilience = 6),
                        nextNodeId = "pz_act4_defense",
                    ),
                ),
            ),

            // ================= ACT 3C =================
            "pz_act3_mesh" to NarrativeNode(
                id = "pz_act3_mesh",
                campaignId = CAMPAIGN_ZERODAY_ID,
                actNumber = 3,
                totalActs = 4,
                category = CrisisCategory.ENERGY_GRID,
                codeTag = "ACT III • RESILIENCE",
                location = "Global Municipal Grid",
                title = "Open Resilience Architecture",
                briefing = "Cities that kept microgrids, offline backups, and verified radio notices active recovered in hours. Now nations vote on whether to fund open resilience everywhere.",
                keyFactBadge = "3-2-1 RECOVERY STANDARD",
                triggeredByLabel = "Triggered by: Offline Backups & Civic Mirrors",
                choices = listOf(
                    BranchChoice(
                        id = "pz_3c_fund",
                        label = "Co-fund decentralized microgrids & redundant cables",
                        subLabel = "No single point of failure for power or internet",
                        isOptimalInsight = true,
                        consequenceTag = "MESH",
                        consequenceSummary = "Cities gain autonomy — final cutover locks in Open Resilience.",
                        intelNote = "Diverse redundant paths dramatically lower the payoff for any attacker targeting central hubs.",
                        meterDelta = MeterDelta(stability = 12, economy = 6, trust = 12, resilience = 18),
                        nextNodeId = "pz_act4_defense",
                    ),
                    BranchChoice(
                        id = "pz_3c_treaty",
                        label = "Fold municipal standards into a binding UN Cyber Treaty",
                        subLabel = "Export resilience blueprints worldwide",
                        isOptimalInsight = true,
                        consequenceTag = "COMPACT",
                        consequenceSummary = "Standards scaled globally — advances to Final Global Compact.",
                        intelNote = "Sharing playbooks lowers adoption costs for lower-income grids facing similar threats.",
                        meterDelta = MeterDelta(stability = 10, economy = 8, trust = 16, resilience = 10),
                        nextNodeId = "pz_act4_compact",
                    ),
                ),
            ),

            // ================= ACT 4A (FINAL) =================
            "pz_act4_compact" to NarrativeNode(
                id = "pz_act4_compact",
                campaignId = CAMPAIGN_ZERODAY_ID,
                actNumber = 4,
                totalActs = 4,
                category = CrisisCategory.CYBER_AI,
                codeTag = "ACT IV • ENDGAME",
                location = "Geneva Assembly",
                title = "The Global Safety Compact",
                briefing = "Protocol Zero-Day reaches its climax. Your final ratification decides whether the digital age turns toward cooperative safety, fortified silos, or lingering fragility.",
                keyFactBadge = "FINAL DECISION • RESHAPES ENDING",
                triggeredByLabel = "Triggered by: Diplomatic & Standards Pathway",
                choices = listOf(
                    BranchChoice(
                        id = "pz_4a_ratify",
                        label = "Ratify the enforceable Cyber & AI Safety Compact",
                        subLabel = "Hotlines, cable protection & provenance standards locked in",
                        isOptimalInsight = true,
                        consequenceTag = "COMPACT",
                        consequenceSummary = "Landmark digital treaty protects vital infrastructure worldwide.",
                        intelNote = "Clear international guardrails make miscalculation far less likely during future outages.",
                        meterDelta = MeterDelta(stability = 14, economy = 8, trust = 16, resilience = 10),
                        nextNodeId = null,
                    ),
                    BranchChoice(
                        id = "pz_4a_open",
                        label = "Back open-source defense stacks & public repair fleets",
                        subLabel = "Put transparency and rapid recovery ahead of secrecy",
                        isOptimalInsight = true,
                        consequenceTag = "MESH",
                        consequenceSummary = "Open resilient backbone cuts outage times by half globally.",
                        intelNote = "Shared defensive tooling helps smaller nations defend hospitals and banks at minimal cost.",
                        meterDelta = MeterDelta(stability = 10, economy = 6, trust = 12, resilience = 18),
                        nextNodeId = null,
                    ),
                    BranchChoice(
                        id = "pz_4a_pause",
                        label = "Defer binding clauses until national reviews end",
                        subLabel = "Leaves grey-zone vulnerabilities open to repeat strikes",
                        isOptimalInsight = false,
                        consequenceTag = "CASCADE",
                        consequenceSummary = "Unresolved rules leave networks brittle against the next wave.",
                        intelNote = "Ambiguity during fast-moving cyber crises encourages aggressive testing of weak links.",
                        meterDelta = MeterDelta(stability = -14, economy = -10, trust = -12, resilience = -12),
                        nextNodeId = null,
                    ),
                ),
            ),

            // ================= ACT 4B (FINAL) =================
            "pz_act4_defense" to NarrativeNode(
                id = "pz_act4_defense",
                campaignId = CAMPAIGN_ZERODAY_ID,
                actNumber = 4,
                totalActs = 4,
                category = CrisisCategory.CYBER_AI,
                codeTag = "ACT IV • ENDGAME",
                location = "Global Operations Grid",
                title = "Zero-Trust Infrastructure Cutover",
                briefing = "The technical overhaul is ready. Decide how nations link their hardened domestic networks back into the global digital economy.",
                keyFactBadge = "FINAL DECISION • RESHAPES ENDING",
                triggeredByLabel = "Triggered by: Technical Hardening Pathway",
                choices = listOf(
                    BranchChoice(
                        id = "pz_4b_mesh",
                        label = "Reconnect as a redundant, open-verified mesh",
                        subLabel = "Microgrids, post-quantum links & offline backups unified",
                        isOptimalInsight = true,
                        consequenceTag = "MESH",
                        consequenceSummary = "Decentralized resilience sets the new global engineering benchmark.",
                        intelNote = "Redundancy turns catastrophic single-cable faults into barely noticeable routing hops.",
                        meterDelta = MeterDelta(stability = 12, economy = 6, trust = 12, resilience = 18),
                        nextNodeId = null,
                    ),
                    BranchChoice(
                        id = "pz_4b_fortress",
                        label = "Maintain hardened national firewalls & strict gating",
                        subLabel = "Tight security at the expense of open global connectivity",
                        isOptimalInsight = false,
                        consequenceTag = "FIREWALL",
                        consequenceSummary = "Domestic systems stay safe inside a slower, splintered web.",
                        intelNote = "Fortress architectures shield domestic assets while raising friction for global science and commerce.",
                        meterDelta = MeterDelta(stability = 4, economy = 8, trust = -14, resilience = 8),
                        nextNodeId = null,
                    ),
                ),
            ),
        )

        val endings = listOf(
            CampaignEnding(
                id = "END_PZ_COMPACT",
                campaignId = CAMPAIGN_ZERODAY_ID,
                title = "The Geneva Cyber Compact",
                archetype = "GLOBAL GUARDIAN",
                tone = EndingTone.TRIUMPH,
                epilogue = "Subsea cable protection, cryptographic provenance feeds, and direct crisis hotlines turned an escalating outage into a historic governance milestone.",
                worldOutlook = "Critical infrastructure enjoys enforceable red lines, and financial markets shrug off synthetic rumors using signed primary-source alerts.",
                requiredTagHint = "Favor transparent verification, hotlines & high Trust",
            ),
            CampaignEnding(
                id = "END_PZ_RESILIENCE",
                campaignId = CAMPAIGN_ZERODAY_ID,
                title = "Open Mesh Resilience",
                archetype = "SYSTEMS ARCHITECT",
                tone = EndingTone.TRANSFORMATION,
                epilogue = "Instead of trusting one fragile corridor, you rebuilt the backbone around redundant cables, post-quantum encryption, microgrids, and offline immutable backups.",
                worldOutlook = "Future disruptions become brief routing hiccups rather than continental emergencies.",
                requiredTagHint = "Prioritize offline backups, PQC & high Resilience",
            ),
            CampaignEnding(
                id = "END_PZ_FORTRESS",
                campaignId = CAMPAIGN_ZERODAY_ID,
                title = "Sovereign Firewalls",
                archetype = "PERIMETER COMMANDER",
                tone = EndingTone.PRAGMATIC,
                epilogue = "Critical domestic systems are heavily armored behind strict gateways—yet the global internet splinters into slower regional blocs trading cautiously.",
                worldOutlook = "Short-term security improves locally, though international science, threat sharing, and cloud innovation slow markedly.",
                requiredTagHint = "Favor isolation, domestic spectrum & strict firewalls",
            ),
            CampaignEnding(
                id = "END_PZ_CASCADE",
                campaignId = CAMPAIGN_ZERODAY_ID,
                title = "Blackout Cascade",
                archetype = "EMERGENCY RESPONSE",
                tone = EndingTone.CRITICAL,
                epilogue = "Ransom payouts, unresolved bottlenecks, and stalled standards left core networks brittle. Opportunistic threats keep utilities and markets perpetually on edge.",
                worldOutlook = "Governments launch costly emergency rebuilds that early resilience planning could have avoided.",
                requiredTagHint = "Triggered when Stability drops or critical reforms stall",
            ),
        )

        CrisisCampaign(
            id = CAMPAIGN_ZERODAY_ID,
            title = "Protocol Zero-Day",
            codeName = "CAMPAIGN 02",
            tagline = "Subsea cables fail as deepfakes trigger panic. Steer grids, satellites, and AI rules to decide the digital ending.",
            actsCount = 4,
            endingsCount = endings.size,
            primaryCategory = CrisisCategory.CYBER_AI,
            imageRes = R.drawable.img_theater_cyber_1798003256792,
            startNodeId = "pz_act1_cable",
            nodes = nodes,
            endings = endings,
        )
    }

    val allCampaigns: List<CrisisCampaign>
        get() = listOf(operationChokepoint, protocolZeroDay)

    fun resolveEnding(
        campaign: CrisisCampaign,
        meters: WorldMeters,
        tags: List<String>,
    ): CampaignEnding {
        val lastTag = tags.lastOrNull()
        val tagCounts = tags.groupingBy { it }.eachCount()

        return if (campaign.id == CAMPAIGN_CHOKEPOINT_ID) {
            when {
                meters.stability < 40 || meters.average < 46 ->
                    campaign.endings.first { it.id == "END_OC_FRACTURE" }
                lastTag == "GREEN_PIVOT" || (meters.resilience >= 78 && (tagCounts["GREEN_PIVOT"] ?: 0) >= 1) ->
                    campaign.endings.first { it.id == "END_OC_GREEN" }
                lastTag == "FORTRESS" || (meters.trust < 50 && meters.economy >= 62) ->
                    campaign.endings.first { it.id == "END_OC_FORTRESS" }
                else ->
                    campaign.endings.first { it.id == "END_OC_ACCORD" }
            }
        } else {
            when {
                meters.stability < 40 || meters.average < 46 || lastTag == "CASCADE" ->
                    campaign.endings.first { it.id == "END_PZ_CASCADE" }
                lastTag == "MESH" || (meters.resilience >= 80 && (tagCounts["MESH"] ?: 0) >= 1) ->
                    campaign.endings.first { it.id == "END_PZ_RESILIENCE" }
                lastTag == "FIREWALL" || (meters.trust < 50 && (tagCounts["FIREWALL"] ?: 0) >= 1) ->
                    campaign.endings.first { it.id == "END_PZ_FORTRESS" }
                else ->
                    campaign.endings.first { it.id == "END_PZ_COMPACT" }
            }
        }
    }
}
