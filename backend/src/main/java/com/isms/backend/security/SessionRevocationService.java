package com.isms.backend.security;

import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
public class SessionRevocationService {

    private final SessionRegistry sessionRegistry;

    public SessionRevocationService(
            SessionRegistry sessionRegistry) {

        this.sessionRegistry = sessionRegistry;
    }

    // Expire all registered sessions belonging to a user
    public void revokeSessions(String username) {

        for (Object principal : sessionRegistry.getAllPrincipals()) {

            if (principal instanceof UserDetails userDetails
                    && username.equals(userDetails.getUsername())) {

                for (SessionInformation session :
                        sessionRegistry.getAllSessions(
                                principal, false)) {

                    session.expireNow();
                }
            }
        }
    }

    // Revoke sessions only after successful database commit
    public void revokeSessionsAfterCommit(String username) {

        if (!TransactionSynchronizationManager
                .isActualTransactionActive()
                || !TransactionSynchronizationManager
                        .isSynchronizationActive()) {

            throw new IllegalStateException(
                    "An active transaction is required"
            );
        }

        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {

                    @Override
                    public void afterCommit() {

                        revokeSessions(username);
                    }
                }
        );
    }
}