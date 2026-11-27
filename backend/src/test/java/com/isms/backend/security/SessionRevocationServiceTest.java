package com.isms.backend.security;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SessionRevocationServiceTest {

    private SessionRegistry sessionRegistry;
    private SessionRevocationService service;

    private UserDetails staff;
    private UserDetails manager;

    @BeforeEach
    void setUp() {

        sessionRegistry = mock(SessionRegistry.class);

        service = new SessionRevocationService(sessionRegistry);

        staff = User.withUsername("test_staff")
                .password("unused-test-password")
                .roles("STAFF")
                .build();

        manager = User.withUsername("test_manager")
                .password("unused-test-password")
                .roles("MANAGER")
                .build();
    }

    @AfterEach
    void cleanUp() {

        if (TransactionSynchronizationManager
                .isSynchronizationActive()) {

            TransactionSynchronizationManager
                    .clearSynchronization();
        }

        TransactionSynchronizationManager
                .setActualTransactionActive(false);
    }

    // SR-01: Revoke a single session
    @Test
    void shouldRevokeUserSession() {

        SessionInformation session =
                mock(SessionInformation.class);

        when(sessionRegistry.getAllPrincipals())
                .thenReturn(List.of(staff));

        when(sessionRegistry.getAllSessions(staff, false))
                .thenReturn(List.of(session));

        service.revokeSessions("test_staff");

        verify(session).expireNow();
    }

    // SR-02: Revoke multiple sessions
    @Test
    void shouldRevokeAllSessionsOfSameUser() {

        SessionInformation firstSession =
                mock(SessionInformation.class);

        SessionInformation secondSession =
                mock(SessionInformation.class);

        when(sessionRegistry.getAllPrincipals())
                .thenReturn(List.of(staff));

        when(sessionRegistry.getAllSessions(staff, false))
                .thenReturn(List.of(
                        firstSession,
                        secondSession
                ));

        service.revokeSessions("test_staff");

        verify(firstSession).expireNow();
        verify(secondSession).expireNow();
    }

    // SR-03: Preserve another user's session
    @Test
    void shouldNotRevokeOtherUsersSessions() {

        SessionInformation staffSession =
                mock(SessionInformation.class);

        SessionInformation managerSession =
                mock(SessionInformation.class);

        when(sessionRegistry.getAllPrincipals())
                .thenReturn(List.of(staff, manager));

        when(sessionRegistry.getAllSessions(staff, false))
                .thenReturn(List.of(staffSession));

        service.revokeSessions("test_staff");

        verify(staffSession).expireNow();

        verify(managerSession, never()).expireNow();

        verify(sessionRegistry, never())
                .getAllSessions(manager, false);
    }

    // SR-04: No matching username
    @Test
    void shouldNotRevokeSessionsForUnknownUser() {

        when(sessionRegistry.getAllPrincipals())
                .thenReturn(List.of(staff, manager));

        service.revokeSessions("unknown_user");

        verify(sessionRegistry, never())
                .getAllSessions(any(), anyBoolean());
    }

    // SR-05: Empty session registry
    @Test
    void shouldHandleEmptySessionRegistry() {

        when(sessionRegistry.getAllPrincipals())
                .thenReturn(List.of());

        assertDoesNotThrow(() ->
                service.revokeSessions("test_staff")
        );

        verify(sessionRegistry, never())
                .getAllSessions(any(), anyBoolean());
    }

    // SR-06: Ignore unsupported principal type
    @Test
    void shouldIgnoreNonUserDetailsPrincipal() {

        when(sessionRegistry.getAllPrincipals())
                .thenReturn(List.of("anonymousUser"));

        assertDoesNotThrow(() ->
                service.revokeSessions("test_staff")
        );

        verify(sessionRegistry, never())
                .getAllSessions(any(), anyBoolean());
    }

    // SR-07: Revoke only after successful commit
    @Test
    void shouldRevokeSessionsOnlyAfterCommit() {

        SessionInformation session =
                mock(SessionInformation.class);

        when(sessionRegistry.getAllPrincipals())
                .thenReturn(List.of(staff));

        when(sessionRegistry.getAllSessions(staff, false))
                .thenReturn(List.of(session));

        TransactionSynchronizationManager
                .setActualTransactionActive(true);

        TransactionSynchronizationManager
                .initSynchronization();

        service.revokeSessionsAfterCommit("test_staff");

        // Session must remain active before commit
        verify(session, never()).expireNow();

        List<TransactionSynchronization> synchronizations =
                TransactionSynchronizationManager
                        .getSynchronizations();

        assertEquals(1, synchronizations.size());

        // Simulate successful transaction commit
        synchronizations.forEach(
                TransactionSynchronization::afterCommit
        );

        verify(session).expireNow();
    }

    // SR-08: Preserve sessions after rollback
    @Test
    void shouldNotRevokeSessionsAfterRollback() {

        TransactionSynchronizationManager
                .setActualTransactionActive(true);

        TransactionSynchronizationManager
                .initSynchronization();

        service.revokeSessionsAfterCommit("test_staff");

        List<TransactionSynchronization> synchronizations =
                TransactionSynchronizationManager
                        .getSynchronizations();

        assertEquals(1, synchronizations.size());

        // Simulate transaction rollback
        synchronizations.forEach(synchronization ->
                synchronization.afterCompletion(
                        TransactionSynchronization.STATUS_ROLLED_BACK
                )
        );

        verifyNoInteractions(sessionRegistry);
    }

    // SR-09: Reject calls without an active transaction
    @Test
    void shouldRejectRevocationWithoutActiveTransaction() {

        IllegalStateException exception =
                assertThrows(
                        IllegalStateException.class,
                        () -> service.revokeSessionsAfterCommit(
                                "test_staff"
                        )
                );

        assertEquals(
                "An active transaction is required",
                exception.getMessage()
        );

        verifyNoInteractions(sessionRegistry);
    }
}