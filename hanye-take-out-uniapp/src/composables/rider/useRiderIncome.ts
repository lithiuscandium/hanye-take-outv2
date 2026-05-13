import { ref } from 'vue'
import type { RiderBill, RiderIncomeSummary } from '@/types/rider'
import { getRiderBillHistoryAPI, getRiderIncomeSummaryAPI } from '@/api/rider'

export const useRiderIncome = () => {
  const incomeSummary = ref<RiderIncomeSummary>({})
  const billHistory = ref<RiderBill[]>([])

  const formatMoney = (money?: number) => Number(money || 0).toFixed(2)

  const formatDateTime = (time?: string) => {
    if (!time) {
      return '-'
    }
    return String(time).replace('T', ' ')
  }

  const loadIncomeAndBills = async (limit = 50) => {
    const [incomeRes, billRes] = await Promise.all([
      getRiderIncomeSummaryAPI(),
      getRiderBillHistoryAPI(limit),
    ])
    if (incomeRes.code === 0) {
      incomeSummary.value = incomeRes.data || {}
    }
    if (billRes.code === 0) {
      billHistory.value = billRes.data || []
    }
  }

  return {
    incomeSummary,
    billHistory,
    formatMoney,
    formatDateTime,
    loadIncomeAndBills,
  }
}
