package org.sigilaris.core.application.feature.log.module

import cats.Monad
import org.sigilaris.core.application.feature.log.transactions.Log
import org.sigilaris.core.application.module.provider.TablesProvider
import org.sigilaris.core.application.security.SignatureVerifier
import org.sigilaris.core.application.state.StoreF
import org.sigilaris.core.application.transactions.Signed

object LogReducer {

  def reduce[F[_]: Monad](signed: Signed[Log])(using provider: TablesProvider[F, Log.ReadsSchema]): StoreF[F][Unit] = {
    val (nameKeyTable *: EmptyTuple) = provider.tables

    for {
      _ <- SignatureVerifier.verifySignature(
        signed,
        signed.value.envelope.createdAt,
        Some("Log")
      )((name, keyId) => nameKeyTable.get(nameKeyTable.brand((name, keyId))))
    } yield ()
  }
}
