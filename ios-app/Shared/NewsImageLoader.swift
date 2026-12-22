import Foundation
import ImageIO
import UIKit

enum NewsImageLoader {
    typealias Fetch = @Sendable (URL) async throws -> Data?

    static let maxPixelSize = 512

    private static let session: URLSession = {
        let configuration = URLSessionConfiguration.ephemeral
        configuration.timeoutIntervalForResource = 3
        return URLSession(configuration: configuration)
    }()

    static func load(_ urls: [URL],
                     fetch: @escaping Fetch = { try await download($0) }) async -> [URL: UIImage] {
        await withTaskGroup(of: (URL, UIImage?).self) { group in
            for url in Set(urls) {
                group.addTask {
                    (url, await loadOne(url, fetch: fetch))
                }
            }
            var images: [URL: UIImage] = [:]
            for await (url, image) in group {
                images[url] = image
            }
            return images
        }
    }

    static func downscale(_ data: Data, maxPixelSize: Int) -> UIImage? {
        guard let source = CGImageSourceCreateWithData(data as CFData, nil) else { return nil }
        let options: [CFString: Any] = [
            kCGImageSourceCreateThumbnailFromImageAlways: true,
            kCGImageSourceCreateThumbnailWithTransform: true,
            kCGImageSourceShouldCacheImmediately: true,
            kCGImageSourceThumbnailMaxPixelSize: maxPixelSize,
        ]
        guard let image = CGImageSourceCreateThumbnailAtIndex(source, 0, options as CFDictionary) else { return nil }
        return UIImage(cgImage: image)
    }

    private static func download(_ url: URL) async throws -> Data? {
        let (data, response) = try await session.data(from: url)
        if let http = response as? HTTPURLResponse, !(200..<300).contains(http.statusCode) {
            NSLog("News image %@ failed: HTTP %ld", url.absoluteString, http.statusCode)
            return nil
        }
        return data
    }

    private static func loadOne(_ url: URL, fetch: Fetch) async -> UIImage? {
        do {
            guard let data = try await fetch(url) else { return nil }
            return downscale(data, maxPixelSize: maxPixelSize)
        } catch {
            NSLog("News image %@ failed: %@", url.absoluteString, "\(error)")
            return nil
        }
    }
}
