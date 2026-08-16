package com.example.services.performance

import android.content.Context
import com.example.services.ai.AiPerformanceCoordinator
import com.example.services.cache.CacheMaintenanceManager
import com.example.services.cache.CachePolicyEngine
import com.example.services.network.NetworkQualityMonitor
import com.example.services.reliability.ConflictResolutionEngine
import com.example.services.reliability.ConnectorReliabilityEngine
import com.example.services.reliability.IdempotencyManager
import com.example.services.reliability.PlatformReliabilityEngine
import com.example.services.search.SearchPerformanceEngine
import com.example.services.sync.DeltaSyncEngine
import com.example.services.sync.SyncCoordinator

/**
 * Phase 15 Unified Production Operations Repository
 * Single-point dependency container and coordinator for scalability, performance,
 * resilience, and operational observability across Maharashtra Student Connect.
 */
class ProductionOperationsRepository(
    val context: Context,
    val performanceTracker: PerformanceTracker = PerformanceTracker(),
    val startupCoordinator: AppStartupCoordinator = AppStartupCoordinator(),
    val cachePolicyEngine: CachePolicyEngine = CachePolicyEngine(),
    val cacheMaintenanceManager: CacheMaintenanceManager = CacheMaintenanceManager(cachePolicyEngine),
    val networkQualityMonitor: NetworkQualityMonitor = NetworkQualityMonitor(context),
    val syncCoordinator: SyncCoordinator = SyncCoordinator(),
    val deltaSyncEngine: DeltaSyncEngine = DeltaSyncEngine(),
    val connectorReliabilityEngine: ConnectorReliabilityEngine = ConnectorReliabilityEngine(),
    val platformReliabilityEngine: PlatformReliabilityEngine = PlatformReliabilityEngine(),
    val idempotencyManager: IdempotencyManager = IdempotencyManager(),
    val conflictResolutionEngine: ConflictResolutionEngine = ConflictResolutionEngine(),
    val searchPerformanceEngine: SearchPerformanceEngine = SearchPerformanceEngine(performanceTracker),
    val aiPerformanceCoordinator: AiPerformanceCoordinator = AiPerformanceCoordinator()
) {

    companion object {
        @Volatile
        private var instance: ProductionOperationsRepository? = null

        fun getInstance(context: Context): ProductionOperationsRepository {
            return instance ?: synchronized(this) {
                instance ?: ProductionOperationsRepository(context.applicationContext).also {
                    instance = it
                }
            }
        }
    }
}
