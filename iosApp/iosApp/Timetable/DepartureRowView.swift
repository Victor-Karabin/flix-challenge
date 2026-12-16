import Shared
import SwiftUI

struct DepartureRowView: View {
    let item: DepartureItem
    @Environment(\.dynamicTypeSize) private var dynamicTypeSize

    private var isLate: Bool {
        switch onEnum(of: item.time) {
        case .late:
            true
        case .onTime, nil:
            false
        }
    }

    private var accessibilityText: String {
        let missing = String(localized: "value_missing_accessibility")
        let lineCode = item.lineCode ?? missing
        let direction = item.direction ?? missing

        switch onEnum(of: item.time) {
        case let .late(time):
            return String(
                format: String(localized: "departure_late_accessibility"),
                lineCode,
                direction,
                time.estimated,
                time.scheduled
            )
        case let .onTime(time):
            return String(format: String(localized: "departure_accessibility"), lineCode, direction, time.time)
        case nil:
            return String(format: String(localized: "departure_accessibility"), lineCode, direction, missing)
        }
    }

    var body: some View {
        Group {
            if dynamicTypeSize.isAccessibilitySize {
                VStack(alignment: .leading) {
                    timeText
                    lineText
                }
            } else {
                HStack(alignment: .firstTextBaseline) {
                    lineText
                    Spacer()
                    timeText
                }
            }
        }
        .listRowSeparatorTint(Color.divider)
        .alignmentGuide(.listRowSeparatorLeading) { $0[.leading] }
        .alignmentGuide(.listRowSeparatorTrailing) { $0[.trailing] }
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(accessibilityText)
        .accessibilityIdentifier(TimetableIdentifier.row.rawValue)
    }

    private var timeText: some View {
        VStack(alignment: .trailing) {
            switch onEnum(of: item.time) {
            case let .late(time):
                Text(time.estimated)
                    .font(.body)
                    .foregroundStyle(Color.late)
                Text(time.scheduled)
                    .font(.subheadline)
                    .foregroundStyle(Color.textSecondary)
                    .strikethrough()
            case let .onTime(time):
                Text(time.time)
                    .font(.body)
                    .foregroundStyle(Color.primary)
            case nil:
                Text(String(localized: "value_missing"))
                    .font(.body)
                    .foregroundStyle(Color.primary)
            }
        }
    }

    private var lineText: some View {
        VStack(alignment: .leading) {
            Text(item.direction ?? String(localized: "value_missing"))
                .font(.body.bold())
                .fixedSize(horizontal: false, vertical: true)
            HStack {
                Text(item.lineCode ?? String(localized: "value_missing"))
                    .font(.subheadline)
                    .foregroundStyle(Color.textSecondary)
                if isLate {
                    Text(String(localized: "departure_late"))
                        .font(.subheadline)
                        .foregroundStyle(Color.late)
                }
            }
        }
    }
}
