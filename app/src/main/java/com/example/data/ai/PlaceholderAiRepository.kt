package com.example.data.ai

import com.example.domain.model.AiAnalysisReport
import com.example.domain.model.CoachChatMessage
import com.example.domain.model.GameCatalogItem
import com.example.domain.model.GameSpecificAdviceSection
import com.example.domain.model.GameStatProfile
import com.example.domain.model.MatchPerformanceRecord
import com.example.domain.model.StructuredRecommendation
import kotlinx.coroutines.delay
import java.util.Locale

class PlaceholderAiRepository : AiRepository {
    override val isUsingPlaceholderPreview: Boolean = true

    override suspend fun generateAnalysisReport(
        game: GameCatalogItem,
        profile: GameStatProfile,
        matches: List<MatchPerformanceRecord>,
        coachingIntensity: String
    ): Result<AiAnalysisReport> {
        delay(450)
        val gameName = if (game.id == "other" && profile.customGameName.isNotBlank()) {
            profile.customGameName
        } else {
            game.displayName
        }

        if (!profile.hasStats && matches.isEmpty()) {
            return Result.failure(
                IllegalStateException("Add at least one stat profile or match log for $gameName before generating an AI analysis.")
            )
        }

        val kd = profile.kdRatio
        val winRate = profile.winRatePercent
        val hs = profile.headshotPercent
        val acc = profile.accuracyPercent
        val dmg = profile.avgDamage
        val survival = profile.survivalRatePercent
        val team = profile.teamPlayScore

        val strongAreas = buildList {
            if (kd >= 2.2) add("Strong duel conversion (${fmt(kd)} K/D) showing decisive gunfight impact.")
            if (winRate >= 28.0) add("High match-closing discipline (${fmt(winRate)}% win rate).")
            if (game.supportsHeadshot && hs >= 28.0) add("Sharp upper-chest/head crosshair discipline (${fmt(hs)}% HS).")
            if (dmg >= 650.0) add("High combat output (${dmg.toInt()} avg damage per match).")
            if (acc >= 26.0) add("Controlled burst tracking (${fmt(acc)}% accuracy).")
            if (survival >= 65.0) add("Smart zone timing & survival awareness (${fmt(survival)}% survival index).")
            if (isEmpty()) add("Solid baseline match volume (${profile.totalMatches} matches logged) ready for structured mechanic scaling.")
        }

        val weakAreas = buildList {
            if (kd < 1.5) add("Low fight conversion (${fmt(kd)} K/D) — losing too many 50/50 opening engagements.")
            if (winRate < 18.0) add("Late-game conversion gap (${fmt(winRate)}% win rate) under high-pressure end zones.")
            if (game.supportsHeadshot && hs in 0.1..21.9) add("Body-shot bias (${fmt(hs)}% headshot rate) increasing time-to-kill.")
            if (acc in 0.1..19.9) add("Spray dispersion & tracking drift (${fmt(acc)}% accuracy).")
            if (dmg in 1.0..449.9) add("Low fight participation / passive mid-game (${dmg.toInt()} avg damage).")
            if (survival < 50.0) add("Early elimination vulnerability (${fmt(survival)}% survival score).")
            if (isEmpty()) add("Micro-consistency under third-party pressure can still be tightened by 10–15%.")
        }

        val consistencyText = when {
            matches.size >= 3 -> {
                val scores = matches.take(6).map { it.performanceScore }
                val spread = (scores.maxOrNull() ?: 0) - (scores.minOrNull() ?: 0)
                if (spread <= 18) "Stable across recent ${scores.size} matches (spread $spread pts). Focus on raising your ceiling."
                else "High variance across recent ${scores.size} matches (spread $spread pts) — hot streaks followed by early exits."
            }
            else -> "Log 3+ individual matches in My Statistics to unlock variance & streak diagnostics."
        }

        val recs = buildStructuredRecommendations(game, gameName, profile, coachingIntensity)
        val gameSpecific = buildGameSpecificSections(game, profile)

        val summary = "[Sample Offline Coach Preview] Based on your ${profile.rankTier} profile in $gameName " +
            "(${profile.totalMatches} matches, ${fmt(kd)} K/D, ${fmt(winRate)}% WR, ${dmg.toInt()} DMG), " +
            "your $coachingIntensity priority is tightening opening duel positioning and raising endgame conversion."

        return Result.success(
            AiAnalysisReport(
                isPlaceholderPreview = true,
                gameDisplayName = gameName,
                overallSummary = summary,
                strongAreas = strongAreas,
                weakAreas = weakAreas,
                consistencyAssessment = consistencyText,
                accuracyAssessment = if (game.supportsAccuracy) {
                    "Current accuracy sits at ${fmt(acc)}% with ${fmt(hs)}% headshot share. Tightening first-3-bullet reset timing cuts TTK."
                } else {
                    "Precision execution sits at ${fmt(acc)}%. Focus on ability/spell timing windows."
                },
                combatAssessment = "K/D of ${fmt(kd)} and ${dmg.toInt()} avg damage indicate ${if (kd >= 2.0) "high fragging leverage" else "opportunities to isolate 1v1 angles before committing"}.",
                survivalAssessment = "Survival index ${fmt(survival)}% — ${if (survival >= 60.0) "strong mid-game rotations" else "avoid hot-drop 50/50 coinflips without utility"}.",
                teamAssessment = "Team synergy rating ${team.toInt()}/100 — coordinate utility, trade-frag timings, and callouts on knockdowns.",
                improvementOpportunities = listOf(
                    "Isolate 1v1 cover peeks instead of wide-swinging multiple angles",
                    "Standardize warm-up aim + reaction drill before ranked queues",
                    "Track post-match mistakes right after losses in Performance History"
                ),
                recommendations = recs,
                gameSpecificSections = gameSpecific
            )
        )
    }

    override suspend fun sendCoachReply(
        game: GameCatalogItem,
        profile: GameStatProfile,
        matches: List<MatchPerformanceRecord>,
        history: List<CoachChatMessage>,
        userMessage: String
    ): Result<String> {
        delay(350)
        val q = userMessage.lowercase()
        val gameName = if (game.id == "other" && profile.customGameName.isNotBlank()) profile.customGameName else game.displayName
        val kd = fmt(profile.kdRatio)
        val wr = fmt(profile.winRatePercent)
        val hs = fmt(profile.headshotPercent)
        val dmg = profile.avgDamage.toInt()
        val acc = fmt(profile.accuracyPercent)

        val body = when {
            q.contains("k/d") || q.contains("kd") ->
                "Looking at your saved $gameName stats ($kd K/D, $dmg avg damage, $wr% win rate):\n" +
                    "1) Stop taking unguarded 50/50 fights off drop—force right-hand/cover peeks.\n" +
                    "2) Trade damage first with utility before wide-peeking.\n" +
                    "3) Review your last ${matches.size} logged matches: cut early-death games by playing slower for the first 90 seconds."

            q.contains("close") || q.contains("cqc") ->
                "To fix close-range fights in $gameName (current K/D: $kd, Accuracy: $acc%):\n" +
                    "• Pre-aim at upper-chest height before rounding corners.\n" +
                    "• Keep crosshairs tighter to cover edges so your strafe speed beats opponent ADS.\n" +
                    "• Run a 5-minute close-range hip-fire & flick drill in the Training Center before ranked."

            q.contains("headshot") || q.contains("hs") ->
                "Your saved headshot percentage in $gameName is $hs%.\n" +
                    "• Raise idle crosshair placement by ~10% above chest level.\n" +
                    if (game.id == "free_fire") "• For Free Fire, use a smooth J-curve upward drag scaled to opponent distance and lower Red Dot sensitivity by 4–6 points if shots overshoot."
                    else "• Practice 3-round burst resets at 15m–30m targets rather than full-auto panicking."

            q.contains("sens") || q.contains("gyro") ->
                buildSensitivityAnswer(game, profile)

            q.contains("weak") ->
                "Based on your $gameName profile (Rank: ${profile.rankTier}, K/D: $kd, HS: $hs%, Win Rate: $wr%):\n" +
                    "• Primary bottleneck: ${if (profile.kdRatio < 1.8) "Early-fight duel survival & trade discipline" else "Endgame rotation timing & consistency"}\n" +
                    "• Secondary bottleneck: ${if (profile.headshotPercent < 25.0 && game.supportsHeadshot) "Headshot conversion ($hs%)" else "Sustained accuracy ($acc%)"}\n" +
                    "Open AI Analysis for the full 5-step corrective breakdown on each area."

            q.contains("7-day") || q.contains("7 day") || q.contains("plan") ->
                "7-Day $gameName Improvement Plan (tailored to your $kd K/D & $wr% WR):\n" +
                    "• Days 1–2: Crosshair placement & sensitivity calibration (15m drills)\n" +
                    "• Days 3–4: Recoil/drag-shot control + close-range strafe duels\n" +
                    "• Days 5–6: Safe zone rotations & endgame utility discipline\n" +
                    "• Day 7: Benchmark test + review 5-match Performance History trend.\n" +
                    "Check off each day inside the Training Center tab!"

            else ->
                "For your $gameName profile (${profile.rankTier} • $kd K/D • $wr% WR • $dmg Avg DMG):\n" +
                    "Focus on disciplined cover usage, pre-aiming common angles, and logging every match so we can track whether your performance is improving or slipping. " +
                    "Ask me about K/D, headshots, close-range fights, sensitivity, weaknesses, or a 7-day plan!"
        }

        return Result.success("[Sample Offline Coach Preview — Firebase AI Logic not connected]\n\n$body")
    }

    private fun buildSensitivityAnswer(game: GameCatalogItem, profile: GameStatProfile): String {
        return when (game.id) {
            "free_fire" ->
                "Recommended Free Fire / FF MAX baseline sensitivity (adjust +/- 5 based on your ${fmt(profile.headshotPercent)}% HS):\n" +
                    "• General: 92–98\n• Red Dot: 85–92\n• 2x Scope: 78–85\n• 4x Scope: 72–80\n• Sniper Scope: 50–60\n• Free Look: 65–75\n" +
                    "Tip: If drag shots fly over the head, reduce Red Dot & General by 4 points."
            "bgmi", "pubg_mobile" ->
                "Recommended ${game.shortName} Gyroscope & Sensitivity baseline (for ${fmt(profile.accuracyPercent)}% accuracy):\n" +
                    "• Camera TPP No Scope: 110–125% | Red Dot: 50–60%\n" +
                    "• ADS Red Dot: 55–65% | 3x: 24–30% | 4x: 18–24%\n" +
                    "• Gyroscope Red Dot: 300–350% | 3x: 220–260% | 6x (3x spray): 120–150%\n" +
                    "Use Always-On Gyro for micro-recoil control while strafing."
            "cod_mobile" ->
                "Recommended COD Mobile Sensitivity (Fixed Speed or Distance Acceleration):\n" +
                    "• Standard Camera: 85–105 | ADS: 95–115\n" +
                    "• Tactical / Red Dot: 90–105 | Sniper: 45–58\n" +
                    "• Enable ADS FOV Sync for consistent muscle memory across weapons."
            else ->
                "Sensitivity tuning rule for ${game.displayName}: lower ADS/scope sensitivity by 10–15% until you can track a moving strafing target cleanly without over-flicking, and keep your hip-fire turn fast enough for a smooth 180-degree snap."
        }
    }

    private fun buildStructuredRecommendations(
        game: GameCatalogItem,
        gameName: String,
        profile: GameStatProfile,
        intensity: String
    ): List<StructuredRecommendation> {
        val recs = mutableListOf<StructuredRecommendation>()

        if (game.supportsHeadshot) {
            recs.add(
                StructuredRecommendation(
                    title = "Crosshair Elevation & Headshot Conversion",
                    priority = if (profile.headshotPercent < 25.0) "HIGH" else "MEDIUM",
                    category = "Aim & Accuracy",
                    whatIsWrong = "Your headshot share (${fmt(profile.headshotPercent)}%) indicates your crosshair rests near torso/leg height before ADS firing.",
                    whyItAffectsPerformance = "Body shots require 2–3 extra bullets per duel, giving opponents time to return fire, pop utility, or escape behind cover.",
                    whatToImprove = "Pre-place your reticle at head/upper-collar height prior to peeking corners and tighten your initial burst/drag motion.",
                    howToPractice = "Spend 10 minutes daily in $gameName training range tracking strafing bots at 15m and 30m focusing solely on first-shot head height.",
                    howToMeasure = "Target +5% headshot rate increase and +0.3 K/D lift across your next 10 logged matches."
                )
            )
        }

        recs.add(
            StructuredRecommendation(
                title = "Opening Duel Positioning & Cover Discipline",
                priority = if (profile.kdRatio < 1.8) "HIGH" else "MEDIUM",
                category = "Combat & Survival",
                whatIsWrong = "With a ${fmt(profile.kdRatio)} K/D and ${fmt(profile.survivalRatePercent)}% survival score, too many fights happen away from hard cover.",
                whyItAffectsPerformance = "Wide-swinging open angles exposes you to crossfires and third-party eliminations, causing inconsistent match scores.",
                whatToImprove = "Enforce the 1-step-to-cover rule: never fire a full spray unless hard cover is within one strafe/slide step.",
                howToPractice = "Play 5 unranked/TDM matches where you reset behind cover after every knock or 1.5s burst before re-peeking a new angle.",
                howToMeasure = "Track deaths-per-match and survival rate in Performance History; aim to cut sub-2-minute eliminations by 40%."
            )
        )

        recs.add(
            StructuredRecommendation(
                title = "$intensity Endgame Conversion & Utility Timing",
                priority = if (profile.winRatePercent < 25.0) "HIGH" else "LOW",
                category = "Macro & Decision Making",
                whatIsWrong = "Win rate (${fmt(profile.winRatePercent)}%) lags behind your raw damage (${profile.avgDamage.toInt()}) due to rushed late-zone rotations.",
                whyItAffectsPerformance = "Rotating late forces fights on low ground with depleted utility, turning high-kill games into 3rd–8th place finishes.",
                whatToImprove = "Secure power positions 30 seconds ahead of zone closes and reserve defensive utility strictly for final-circle engagements.",
                howToPractice = "Run 5 consecutive sessions focusing on rotating early with full defensive utility and tracking endgame survival placement.",
                howToMeasure = "Log placement and win status after every ranked session; aim for +6% win rate over a 14-day rolling window."
            )
        )

        return recs
    }

    private fun buildGameSpecificSections(
        game: GameCatalogItem,
        profile: GameStatProfile
    ): List<GameSpecificAdviceSection> {
        return when (game.id) {
            "free_fire" -> listOf(
                GameSpecificAdviceSection(
                    heading = "Sensitivity & Drag-Headshot Calibration",
                    items = listOf(
                        "General: 95 | Red Dot: 88 | 2x Scope: 82 | 4x Scope: 76 | Sniper: 55",
                        "Scale drag speed to distance: short upward flick at close range, controlled smooth lift at mid-range."
                    )
                ),
                GameSpecificAdviceSection(
                    heading = "HUD, Character Combos & Weapons",
                    items = listOf(
                        "HUD: Switch to 3-finger or 4-finger claw so crouch + gloo wall deploys instantly after a headshot spray.",
                        "Active/Passive Combo: Tatsuya or Orion + Kelly + Hayato + Moco for aggressive rush & armor penetration.",
                        "Weapon Pairing: MP40 / M1887 (close) + Woodpecker / SCAR / M82B (mid-long) + fast gloo wall resets."
                    )
                )
            )
            "bgmi", "pubg_mobile" -> listOf(
                GameSpecificAdviceSection(
                    heading = "Gyroscope & Recoil Control",
                    items = listOf(
                        "Enable Gyroscope (Always On): Red Dot 320%, 3x 240%, 4x 195% to pull vertical recoil smoothly while strafing.",
                        "Crouch before 4x/6x sprays in Training Ground to tighten bullet grouping by ~30%."
                    )
                ),
                GameSpecificAdviceSection(
                    heading = "Combat, Rotations & Loadout",
                    items = listOf(
                        "Close-Range (CQC): Jiggle-peek right-hand angles with pre-fire hip-fire before ADS lock.",
                        "Landing & Rotations: Drop adjacent to high-tier compounds, loot 90s, then rotate early to center-zone ridges.",
                        "Weapon Combo: M416 + DBS/UMP45 for compound pushes, or M416 + Mini14/Kar98k for open zones."
                    )
                )
            )
            "cod_mobile" -> listOf(
                GameSpecificAdviceSection(
                    heading = "Loadout, Movement & Sensitivity",
                    items = listOf(
                        "Movement: Chain slide-cancel into ADS jump-peeks to break opponent aim assist on tight corners.",
                        "Sensitivity: Turn on Speed Acceleration only if playing 2-thumb; use Fixed Speed for 4-finger claw.",
                        "MP vs BR Focus: Run high-mobility SMG/AR builds for Hardpoint/S&D and kinetic armor + trap/smoke utility in BR."
                    )
                )
            )
            "valorant" -> listOf(
                GameSpecificAdviceSection(
                    heading = "Crosshair Discipline & Utility Timing",
                    items = listOf(
                        "Keep crosshair at head-line on every off-angle; avoid staring at the floor while rotating.",
                        "Counter-strafe cleanly before firing Vandal/Phantom bursts (2–3 bullets, reset, strafe)."
                    )
                )
            )
            "clash_of_clans" -> listOf(
                GameSpecificAdviceSection(
                    heading = "Attack Funneling & War Execution",
                    items = listOf(
                        "Spend 30 seconds scouting Clan Castle lure range, scattershot/inferno compartments, and sweepers before dropping troops.",
                        "Always establish a clean two-sided funnel with Baby Dragons / Sneaky Goblins before committing your main smash or Root Rider push."
                    )
                )
            )
            "minecraft" -> listOf(
                GameSpecificAdviceSection(
                    heading = "PvP Mechanics & Movement Tech",
                    items = listOf(
                        "Master W-tap / S-tap sprint resets to maximize knockback and hold opponents at max 3-block reach.",
                        "Practice hotbar keybinds for water bucket clutches, ender pearls, and instant gapple swaps."
                    )
                )
            )
            else -> listOf(
                GameSpecificAdviceSection(
                    heading = "${game.shortName} Mechanical & Tactical Focus",
                    items = listOf(
                        "Align your sensitivity so a full comfortable swipe performs a clean 180-degree turn without jitter.",
                        "Review deaths in batches of 5 matches to isolate whether positioning, aim, or resource timing caused the loss."
                    )
                )
            )
        }
    }

    private fun fmt(value: Double): String = String.format(Locale.US, "%.1f", value)
}
