package app.faylumi.core.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import app.faylumi.R
import app.faylumi.data.preferences.DashboardDensity
import app.faylumi.data.preferences.DashboardSection

/**
 * Maps built-in stored keys (categories, locations, templates, enums) to localized UI labels
 * without altering the portable English keys stored inside the Room database / JSON backups.
 */
object LocalizedLabels {

    @Composable
    fun category(raw: String): String = when (raw) {
        "Personal" -> stringResource(R.string.cat_personal)
        "Home" -> stringResource(R.string.cat_home)
        "Learning" -> stringResource(R.string.cat_learning)
        "Work" -> stringResource(R.string.cat_work)
        "Travel" -> stringResource(R.string.cat_travel)
        "Food" -> stringResource(R.string.cat_food)
        "Health and Safety" -> stringResource(R.string.cat_health_safety)
        "Technology" -> stringResource(R.string.cat_technology)
        "Other" -> stringResource(R.string.cat_other)
        "General" -> stringResource(R.string.cat_general)
        "Income" -> stringResource(R.string.records_tab_income)
        else -> raw
    }

    @Composable
    fun location(raw: String): String = when (raw) {
        "Kitchen" -> stringResource(R.string.loc_kitchen)
        "Bedroom" -> stringResource(R.string.loc_bedroom)
        "Living Room" -> stringResource(R.string.loc_living_room)
        "Bathroom" -> stringResource(R.string.loc_bathroom)
        "Cupboard" -> stringResource(R.string.loc_cupboard)
        "Store Room" -> stringResource(R.string.loc_store_room)
        "Office" -> stringResource(R.string.loc_office)
        "Bag" -> stringResource(R.string.loc_bag)
        else -> raw
    }

    @Composable
    fun templateTitle(id: String, fallback: String): String = when (id) {
        "tpl-daily-routine" -> stringResource(R.string.tpl_daily_routine_title)
        "tpl-weekly-plan" -> stringResource(R.string.tpl_weekly_plan_title)
        "tpl-shopping" -> stringResource(R.string.tpl_shopping_title)
        "tpl-travel-packing" -> stringResource(R.string.tpl_travel_packing_title)
        "tpl-study-session" -> stringResource(R.string.tpl_study_session_title)
        "tpl-home-cleaning" -> stringResource(R.string.tpl_home_cleaning_title)
        "tpl-project-plan" -> stringResource(R.string.tpl_project_plan_title)
        "tpl-recipe" -> stringResource(R.string.tpl_recipe_title)
        "tpl-device-maintenance" -> stringResource(R.string.tpl_device_maintenance_title)
        else -> fallback
    }

    @Composable
    fun templateDesc(id: String, fallback: String): String = when (id) {
        "tpl-daily-routine" -> stringResource(R.string.tpl_daily_routine_desc)
        "tpl-weekly-plan" -> stringResource(R.string.tpl_weekly_plan_desc)
        "tpl-shopping" -> stringResource(R.string.tpl_shopping_desc)
        "tpl-travel-packing" -> stringResource(R.string.tpl_travel_packing_desc)
        "tpl-study-session" -> stringResource(R.string.tpl_study_session_desc)
        "tpl-home-cleaning" -> stringResource(R.string.tpl_home_cleaning_desc)
        "tpl-project-plan" -> stringResource(R.string.tpl_project_plan_desc)
        "tpl-recipe" -> stringResource(R.string.tpl_recipe_desc)
        "tpl-device-maintenance" -> stringResource(R.string.tpl_device_maintenance_desc)
        else -> fallback
    }

    @Composable
    fun priority(raw: String): String = when (raw.uppercase()) {
        "LOW" -> stringResource(R.string.priority_low)
        "MEDIUM" -> stringResource(R.string.priority_medium)
        "HIGH" -> stringResource(R.string.priority_high)
        else -> raw
    }

    @Composable
    fun repeatRule(raw: String): String = when (raw.uppercase()) {
        "NONE" -> stringResource(R.string.repeat_none)
        "DAILY" -> stringResource(R.string.repeat_daily)
        "WEEKLY" -> stringResource(R.string.repeat_weekly)
        "MONTHLY" -> stringResource(R.string.repeat_monthly)
        "QUARTERLY" -> stringResource(R.string.repeat_quarterly)
        else -> raw
    }

    @Composable
    fun noteType(raw: String): String = when (raw.uppercase()) {
        "ALL" -> stringResource(R.string.filter_all)
        "FAV" -> stringResource(R.string.action_favorite)
        "NOTE" -> stringResource(R.string.type_note)
        "IDEA" -> stringResource(R.string.type_idea)
        "BOOKMARK" -> stringResource(R.string.type_bookmark)
        "DOC_REF" -> stringResource(R.string.type_doc_ref)
        "CARDS" -> stringResource(R.string.nav_life_cards)
        else -> raw
    }

    @Composable
    fun sectionType(raw: String): String = when (raw.uppercase()) {
        "TEXT" -> stringResource(R.string.sec_text)
        "HEADING" -> stringResource(R.string.sec_heading)
        "NUMBERED" -> stringResource(R.string.sec_numbered)
        "NOTE" -> stringResource(R.string.type_note)
        "CHECKLIST" -> stringResource(R.string.label_checklist)
        "DIVIDER" -> stringResource(R.string.sec_divider)
        else -> raw
    }

    @Composable
    fun swatchName(hex: String, fallback: String): String = when (hex.uppercase()) {
        "#55B9A7" -> stringResource(R.string.color_teal)
        "#F5B8A5" -> stringResource(R.string.color_peach)
        "#F4D879" -> stringResource(R.string.color_yellow)
        "#B8A9E8" -> stringResource(R.string.color_lavender)
        "#2D7A6D" -> stringResource(R.string.color_deep_teal)
        else -> fallback
    }

    @Composable
    fun density(d: DashboardDensity): String = when (d) {
        DashboardDensity.COMPACT -> stringResource(R.string.density_compact)
        DashboardDensity.COMFORTABLE -> stringResource(R.string.density_comfortable)
    }

    @Composable
    fun dashboardSection(sec: DashboardSection): String = when (sec) {
        DashboardSection.QUICK_CAPTURE -> stringResource(R.string.home_section_quick_capture)
        DashboardSection.PINNED_CARDS -> stringResource(R.string.home_section_pinned_cards)
        DashboardSection.TODAY_TASKS -> stringResource(R.string.home_section_today_tasks)
        DashboardSection.UPCOMING_REMINDERS -> stringResource(R.string.home_section_upcoming_reminders)
        DashboardSection.ROUTINES -> stringResource(R.string.home_section_routines)
        DashboardSection.RECENT_TOOLS -> stringResource(R.string.home_section_recent_tools)
    }
}
