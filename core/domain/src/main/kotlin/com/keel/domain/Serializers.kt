package com.keel.domain

import java.time.DayOfWeek
import java.time.LocalDate
import kotlinx.serialization.KSerializer
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

/** ISO local date, e.g. 2026-12-22. */
object LocalDateSerializer : KSerializer<LocalDate> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("LocalDate", PrimitiveKind.STRING)
    override fun serialize(encoder: Encoder, value: LocalDate) = encoder.encodeString(value.toString())
    override fun deserialize(decoder: Decoder): LocalDate = LocalDate.parse(decoder.decodeString())
}

/** Inclusive date range as "from/to". */
object LocalDateRangeSerializer : KSerializer<ClosedRange<LocalDate>> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("LocalDateRange", PrimitiveKind.STRING)
    override fun serialize(encoder: Encoder, value: ClosedRange<LocalDate>) =
        encoder.encodeString("${value.start}/${value.endInclusive}")
    override fun deserialize(decoder: Decoder): ClosedRange<LocalDate> {
        val (from, to) = decoder.decodeString().split("/", limit = 2)
        return LocalDate.parse(from)..LocalDate.parse(to)
    }
}

object DayOfWeekSerializer : KSerializer<DayOfWeek> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("DayOfWeek", PrimitiveKind.INT)
    override fun serialize(encoder: Encoder, value: DayOfWeek) = encoder.encodeInt(value.value)
    override fun deserialize(decoder: Decoder): DayOfWeek = DayOfWeek.of(decoder.decodeInt())
}

object DayOfWeekSetSerializer : KSerializer<Set<DayOfWeek>> {
    private val list = ListSerializer(DayOfWeekSerializer)
    override val descriptor: SerialDescriptor = list.descriptor
    override fun serialize(encoder: Encoder, value: Set<DayOfWeek>) = list.serialize(encoder, value.toList())
    override fun deserialize(decoder: Decoder): Set<DayOfWeek> = list.deserialize(decoder).toSet()
}
