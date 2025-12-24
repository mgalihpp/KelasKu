package com.mgalihpp.kelasku.data.local

import androidx.room.TypeConverter
import com.mgalihpp.kelasku.data.model.Priority
import com.mgalihpp.kelasku.data.model.PomodoroType
import com.mgalihpp.kelasku.data.model.WeekType

class Converters {
    @TypeConverter
    fun fromPriority(priority: Priority): String = priority.name

    @TypeConverter
    fun toPriority(value: String): Priority = Priority.valueOf(value)

    @TypeConverter
    fun fromWeekType(weekType: WeekType): String = weekType.name

    @TypeConverter
    fun toWeekType(value: String): WeekType = WeekType.valueOf(value)

    @TypeConverter
    fun fromPomodoroType(type: PomodoroType): String = type.name

    @TypeConverter
    fun toPomodoroType(value: String): PomodoroType = PomodoroType.valueOf(value)

    @TypeConverter
    fun fromStringList(list: List<String>?): String? = list?.joinToString(",")

    @TypeConverter
    fun toStringList(value: String?): List<String>? = value?.split(",")?.filter { it.isNotEmpty() }
}
