import Shared
import SwiftUI

struct DepartureRowView: View {
    let item: DepartureItem
    @Environment(\.dynamicTypeSize) private var dynamicTypeSize

    private var accessibilityText: String {
        let missing = String(localized: "value_missing_accessibility")

        return String(
            format: String(localized: "departure_accessibility"),
            item.lineCode ?? missing,
            item.direction ?? missing,
            item.time ?? missing
        )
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
        Text(item.time ?? String(localized: "value_missing"))
            .font(.body)
    }

    private var lineText: some View {
        VStack(alignment: .leading) {
            Text(item.direction ?? String(localized: "value_missing"))
                .font(.body.bold())
                .fixedSize(horizontal: false, vertical: true)
            Text(item.lineCode ?? String(localized: "value_missing"))
                .font(.subheadline)
                .foregroundStyle(Color.textSecondary)
        }
    }
}
