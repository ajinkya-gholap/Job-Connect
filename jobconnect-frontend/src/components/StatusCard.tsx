import type { AppInfo } from '../types/system'
import styles from './StatusCard.module.scss'

interface StatusCardProps {
  info: AppInfo
}

export function StatusCard({ info }: StatusCardProps) {
  const isUp = info.status === 'UP'

  return (
    <div className={styles.card}>
      <div className={styles.header}>
        <h2 className={styles.title}>{info.name}</h2>
        <span className={`${styles.badge} ${isUp ? styles.badgeUp : styles.badgeDown}`}>
          {info.status}
        </span>
      </div>
      <dl className={styles.details}>
        <div className={styles.row}>
          <dt className={styles.term}>Version:</dt>
          <dd className={styles.value}>{info.version}</dd>
        </div>
        <div className={styles.row}>
          <dt className={styles.term}>Server time:</dt>
          <dd className={styles.value}>{new Date(info.serverTime).toLocaleString()}</dd>
        </div>
      </dl>
    </div>
  )
}