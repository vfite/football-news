import XCTest
import UIKit
@testable import football

final class NewsImageLoaderTests: XCTestCase {

    private struct FetchFailed: Error {}

    private let urls = (0..<3).map { URL(string: "https://images.example/\($0).jpg")! }

    private func jpeg(width: Int, height: Int) -> Data {
        let format = UIGraphicsImageRendererFormat()
        format.scale = 1
        let renderer = UIGraphicsImageRenderer(size: CGSize(width: width, height: height), format: format)
        return renderer.jpegData(withCompressionQuality: 0.8) { context in
            UIColor.red.setFill()
            context.fill(CGRect(x: 0, y: 0, width: width, height: height))
        }
    }

    func testDownscalesTheLongerSideToTheLimit() throws {
        let image = try XCTUnwrap(NewsImageLoader.downscale(jpeg(width: 1000, height: 500), maxPixelSize: 400))

        XCTAssertEqual(image.cgImage?.width, 400)
        XCTAssertEqual(image.cgImage?.height, 200)
    }

    func testKeepsASmallerImageAtItsSize() throws {
        let image = try XCTUnwrap(NewsImageLoader.downscale(jpeg(width: 350, height: 252), maxPixelSize: 480))

        XCTAssertEqual(image.cgImage?.width, 350)
        XCTAssertEqual(image.cgImage?.height, 252)
    }

    func testDataThatIsNotAnImageGivesNoImage() {
        XCTAssertNil(NewsImageLoader.downscale(Data("not an image".utf8), maxPixelSize: 480))
    }

    func testLoadsEveryImageInParallel() async {
        let data = jpeg(width: 10, height: 10)
        let started = Date()

        let images = await NewsImageLoader.load(urls) { _ in
            try await Task.sleep(nanoseconds: 300_000_000)
            return data
        }

        XCTAssertEqual(Set(images.keys), Set(urls))
        XCTAssertLessThan(Date().timeIntervalSince(started), 0.8)
    }

    func testAFailedDownloadLeavesOnlyThatImageOut() async {
        let data = jpeg(width: 10, height: 10)

        let images = await NewsImageLoader.load(urls) { [urls] url in
            if url == urls[1] { throw FetchFailed() }
            return data
        }

        XCTAssertEqual(Set(images.keys), [urls[0], urls[2]])
    }
}
