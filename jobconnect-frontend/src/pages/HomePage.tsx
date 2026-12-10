import { StatusCard } from '../components/StatusCard'
import { useSystemInfo } from '../hooks/useSystemInfo'
import styles from './HomePage.module.scss'

export function HomePage() {
  const { data, isLoading, isError, refetch, isFetching } = useSystemInfo()

  return (
    <main className={styles.page}>
      <h1 className={styles.title}>JobConnect</h1>
      <p className={styles.subtitle}>Backend connection check</p>

      <div className={styles.content}>
        {isLoading && <div className={styles.skeleton} aria-label="Loading" />}

        {isError && (
          <div className={styles.errorBox}>
            <p className={styles.errorTitle}>Cannot reach the backend.</p>
            <p className={styles.errorText}>Make sure Spring Boot is running on port 8080.</p>
            <button className={`${styles.btn} ${styles.btnPrimary}`} onClick={() => refetch()}>
              Try again
            </button>
          </div>
        )}

        {data && <StatusCard info={data} />}
      </div>

      {data && (
        <button
          className={`${styles.btn} ${styles.btnSecondary}`}
          onClick={() => refetch()}
          disabled={isFetching}
        >
          {isFetching ? 'Refreshing...' : 'Refresh'}
        </button>
      )}
    </main>
  )
}