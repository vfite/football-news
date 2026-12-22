import Foundation
import UIKit
import WidgetKit

struct NewsStory: Equatable {
    let link: String
    let title: String
    var category: String? = nil
    var imageURL: URL? = nil
}

struct NewsEntry: TimelineEntry, Equatable {
    enum Content: Equatable {
        case story(NewsStory, fetchedAt: Date)
        case noNews
    }

    let date: Date
    let content: Content
    var image: UIImage? = nil
}

struct NewsTimelinePlan: Equatable {
    let entries: [NewsEntry]
    let reloadAt: Date
}

enum NewsTimeline {
    static let staleAfter: TimeInterval = 2 * 60 * 60
    static let entryInterval: TimeInterval = 15 * 60
    static let maxEntries = 8

    static func updatedLabel(fetchedAt: Date, timeZone: TimeZone = .current) -> String {
        let formatter = DateFormatter()
        formatter.locale = Locale(identifier: "en_US_POSIX")
        formatter.timeZone = timeZone
        formatter.dateFormat = "HH:mm"
        return "updated \(formatter.string(from: fetchedAt))"
    }

    static func needsRefresh(fetchedAt: Date?, now: Date) -> Bool {
        guard let fetchedAt = fetchedAt else { return true }
        return now.timeIntervalSince(fetchedAt) >= staleAfter
    }

    static func plan(stories: [NewsStory], fetchedAt: Date?, now: Date) -> NewsTimelinePlan {
        guard let fetchedAt = fetchedAt, !stories.isEmpty else {
            return NewsTimelinePlan(entries: [NewsEntry(date: now, content: .noNews)],
                                    reloadAt: now + entryInterval)
        }
        let entries = stories.prefix(maxEntries).enumerated().map { index, story in
            NewsEntry(date: now + Double(index) * entryInterval,
                      content: .story(story, fetchedAt: fetchedAt))
        }
        return NewsTimelinePlan(entries: entries,
                                reloadAt: now + Double(entries.count) * entryInterval)
    }
}
