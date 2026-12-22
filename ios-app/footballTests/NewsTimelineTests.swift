import XCTest
@testable import football

final class NewsTimelineTests: XCTestCase {

    private let now = Date(timeIntervalSince1970: 1_800_000_000)
    private let minute: TimeInterval = 60

    private func stories(_ count: Int) -> [NewsStory] {
        (0..<count).map { NewsStory(link: "https://news.example/\($0)", title: "News \($0)") }
    }

    func testNeverFetchedNeedsRefresh() {
        XCTAssertTrue(NewsTimeline.needsRefresh(fetchedAt: nil, now: now))
    }

    func testSnapshotYoungerThanTwoHoursDoesNotNeedRefresh() {
        XCTAssertFalse(NewsTimeline.needsRefresh(fetchedAt: now - 119 * minute, now: now))
    }

    func testSnapshotTwoHoursOldNeedsRefresh() {
        XCTAssertTrue(NewsTimeline.needsRefresh(fetchedAt: now - 120 * minute, now: now))
    }

    func testPagesThroughAtMostEightStoriesFifteenMinutesApart() {
        let fetchedAt = now - 10 * minute
        let plan = NewsTimeline.plan(stories: stories(10), fetchedAt: fetchedAt, now: now)

        XCTAssertEqual(plan.entries, (0..<8).map { i in
            NewsEntry(date: now + Double(i) * 15 * minute,
                      content: .story(NewsStory(link: "https://news.example/\(i)", title: "News \(i)"), fetchedAt: fetchedAt))
        })
    }

    func testFullTimelineReloadsAfterTwoHours() {
        let plan = NewsTimeline.plan(stories: stories(10), fetchedAt: now, now: now)

        XCTAssertEqual(plan.reloadAt, now + 120 * minute)
    }

    func testShortTimelineGivesTheLastStoryItsFullFifteenMinutes() {
        let plan = NewsTimeline.plan(stories: stories(3), fetchedAt: now, now: now)

        XCTAssertEqual(plan.entries.count, 3)
        XCTAssertEqual(plan.reloadAt, now + 45 * minute)
    }

    func testFetchedButEmptyShowsNoNewsAndRetriesInFifteenMinutes() {
        let plan = NewsTimeline.plan(stories: [], fetchedAt: now, now: now)

        XCTAssertEqual(plan, NewsTimelinePlan(entries: [NewsEntry(date: now, content: .noNews)],
                                              reloadAt: now + 15 * minute))
    }

    func testNeverFetchedShowsNoNews() {
        let plan = NewsTimeline.plan(stories: [], fetchedAt: nil, now: now)

        XCTAssertEqual(plan.entries, [NewsEntry(date: now, content: .noNews)])
    }

    func testUpdatedLabelShowsHoursAndMinutesInTheGivenTimeZone() {
        let fetchedAt = Date(timeIntervalSince1970: 1_800_000_000)
        let utcPlusTwo = TimeZone(secondsFromGMT: 2 * 60 * 60)!

        XCTAssertEqual(NewsTimeline.updatedLabel(fetchedAt: fetchedAt, timeZone: utcPlusTwo), "updated 10:00")
    }
}
