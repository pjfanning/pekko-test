package org.example.pekko

import org.apache.pekko.NotUsed
import org.apache.pekko.actor.ActorSystem
import org.apache.pekko.stream.scaladsl.{Sink, Source}
import org.apache.pekko.util.ByteString
import org.scalatest.BeforeAndAfterAll
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

import java.util.concurrent.atomic.AtomicInteger
import scala.concurrent.Await
import scala.concurrent.duration.Duration

class RecoverWithSpec extends AnyWordSpec with Matchers with BeforeAndAfterAll {
  private implicit val system: ActorSystem = ActorSystem("RecoverWithSpec")

  override def afterAll(): Unit = {
    system.terminate()
  }

  "RecoverWithRetries" should {
    "work with failedSource" in {
      val counter = new AtomicInteger()

      val source =
        withRetriesTest(failedSource("origin")) { _ =>
          counter.incrementAndGet()
          failedSource("does not work")
        } { _ =>
          counter.get() < 3
        }

      assertThrows[ArithmeticException] {
        Await.result(source.runWith(Sink.ignore), Duration.Inf)
      }

      assert(counter.get() == 3)
    }
    "work with failedSource1" in {
      val counter = new AtomicInteger()

      val source =
        withRetriesTest(failedSource("origin")) { _ =>
          counter.incrementAndGet()
          failedSource1("works")
        } { _ =>
          counter.get() < 3
        }

      assertThrows[ArithmeticException] {
        Await.result(source.runWith(Sink.ignore), Duration.Inf)
      }

      // this counter returns 3 for Pekko before 1.2.0
      assert(counter.get() == 1)
    }
  }

  private def withRetriesTest(originSource: Source[ByteString, Any])(fallbackTo: Long => Source[ByteString, NotUsed])(shouldRetry: Throwable => Boolean = { _ => true }): Source[ByteString, NotUsed] =
    originSource.recoverWithRetries(
      -1,
      {
        case e: Throwable if shouldRetry(e) =>
          fallbackTo(0)
      }
    ).mapMaterializedValue(_ => NotUsed)

  private def failedSource(message: String): Source[ByteString, NotUsed] =
    Source.failed(new ArithmeticException(message))

  private def failedSource1(message: String): Source[ByteString, NotUsed] =
    Source.single(5).map(_ / 0).map(s => ByteString.fromString(s.toString))
}
