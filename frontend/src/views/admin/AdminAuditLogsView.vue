<template>
  <AdminLayout>
    <div class="space-y-6">
      <PageHeader
        title="Nhật ký an ninh hệ thống"
        eyebrow="Quản trị"
        description="Tra cứu các sự kiện nhạy cảm: đăng nhập, khóa tài khoản, đổi vai trò, xem bệnh án, truy cập trái phép, xóa dữ liệu, xuất báo cáo."
      />

      <!-- Thanh cảnh báo nổi bật khi có truy cập trái phép -->
      <div
        v-if="deniedCount > 0"
        class="flex items-center gap-3 rounded-lg border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-800"
        role="alert"
      >
        <i
          class="fa-solid fa-shield-halved text-lg text-red-600"
          aria-hidden="true"
        ></i>
        <span>
          Phát hiện <strong class="font-bold">{{ deniedCount }}</strong> sự kiện
          cảnh báo
          <span
            class="rounded bg-red-100 px-1.5 py-0.5 font-mono text-xs font-bold text-red-700"
            >ACCESS_DENIED</span
          >
          trong trang hiện tại. Vui lòng kiểm tra địa chỉ IP và người thực hiện.
        </span>
      </div>

      <!-- Bộ lọc -->
      <form
        class="grid gap-4 rounded-lg border border-slate-200 bg-white p-4 shadow-sm md:grid-cols-[130px_1fr_160px_160px_160px_auto]"
        @submit.prevent="reload"
      >
        <BaseInput
          id="audit-actor"
          v-model="filters.actorUserId"
          label="Mã người dùng"
          type="number"
          placeholder="Ví dụ: 1"
        />
        <BaseSelect
          id="audit-action"
          v-model="filters.actionCode"
          label="Hành động"
          placeholder="Tất cả"
          :options="actionOptions"
        />
        <BaseInput
          id="audit-ip"
          v-model="filters.ipAddress"
          label="Địa chỉ IP"
          placeholder="Ví dụ: 127.0.0.1"
        />
        <BaseDatePicker
          id="audit-from"
          v-model="filters.from"
          label="Từ ngày"
        />
        <BaseDatePicker id="audit-to" v-model="filters.to" label="Đến ngày" />
        <div class="flex items-end gap-2">
          <BaseButton
            type="submit"
            class="w-full"
            :loading="loading"
            icon="fa-solid fa-magnifying-glass"
            >Lọc</BaseButton
          >
        </div>
      </form>

      <DataTable
        :columns="columns"
        :rows="displayedLogs"
        :loading="loading"
        :error="error"
        empty-text="Chưa có sự kiện phù hợp"
      >
        <template #cell-createdAt="{ value }">{{
          formatDateTime(value)
        }}</template>
        <template #cell-actionCode="{ value }">
          <span
            class="inline-flex items-center gap-1.5 rounded-full px-2.5 py-1 font-mono text-xs font-semibold"
            :class="actionBadgeClass(value)"
          >
            <i
              v-if="isAccessDenied(value)"
              class="fa-solid fa-triangle-exclamation"
              aria-hidden="true"
            ></i>
            {{ value }}
          </span>
        </template>
        <template #cell-entity="{ row }"
          >{{ row.entityType
          }}<span v-if="row.entityId"> #{{ row.entityId }}</span></template
        >
        <template #cell-ipAddress="{ value }">
          <span class="font-mono text-xs text-slate-700">{{
            value || "-"
          }}</span>
        </template>
        <template #footer>
          <Pagination
            :page="page"
            :total-pages="totalPages"
            @update:page="changePage"
          />
        </template>
      </DataTable>
    </div>
  </AdminLayout>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from "vue";
import AdminLayout from "@/layouts/AdminLayout.vue";
import {
  BaseButton,
  BaseDatePicker,
  BaseInput,
  BaseSelect,
  DataTable,
  PageHeader,
  Pagination,
} from "@/components/ui";
import { auditLogsApi } from "@/api/auditLogs";
import { usePagination } from "@/composables/usePagination";
import { apiErrorMessage } from "@/utils/apiErrorMessage";
import { formatDateTime } from "@/utils/formatters";
import { cleanParams } from "@/utils/params";

// Chỉ hiển thị dữ liệu hành chính của sự kiện; không hiển thị metadata vì có thể chứa mã bệnh án.
const columns = [
  { key: "createdAt", label: "Thời gian" },
  {
    key: "actorUserId",
    label: "Người thực hiện",
    formatter: (value) => (value ? `#${value}` : "Khách"),
  },
  { key: "actionCode", label: "Hành động" },
  { key: "entity", label: "Đối tượng" },
  { key: "ipAddress", label: "Địa chỉ IP" },
];

const filters = reactive({
  actorUserId: "",
  actionCode: "",
  ipAddress: "",
  from: "",
  to: "",
});
const logs = ref([]);
const actionOptions = ref([]);
const loading = ref(false);
const error = ref("");
const { page, size, totalPages, setPageResponse, reset } = usePagination({
  size: 20,
});

function isAccessDenied(code) {
  return String(code || "")
    .toUpperCase()
    .includes("ACCESS_DENIED");
}

function actionBadgeClass(code) {
  const upper = String(code || "").toUpperCase();
  if (upper.includes("ACCESS_DENIED")) {
    return "border border-red-300 bg-red-100 text-red-700";
  }
  if (
    upper.includes("DELETE") ||
    upper.includes("LOCK") ||
    upper.includes("FAIL")
  ) {
    return "bg-amber-100 text-amber-800";
  }
  if (upper.includes("LOGIN") || upper.includes("LOGOUT")) {
    return "bg-sky-100 text-sky-800";
  }
  return "bg-slate-100 text-slate-800";
}

const displayedLogs = computed(() => {
  const ipQuery = filters.ipAddress.trim().toLowerCase();
  if (!ipQuery) return logs.value;
  return logs.value.filter((row) =>
    String(row.ipAddress || "")
      .toLowerCase()
      .includes(ipQuery),
  );
});

const deniedCount = computed(
  () =>
    displayedLogs.value.filter((row) => isAccessDenied(row.actionCode)).length,
);

async function loadLogs() {
  loading.value = true;
  error.value = "";
  try {
    const apiParams = {
      actorUserId: filters.actorUserId,
      actionCode: filters.actionCode,
      from: filters.from,
      to: filters.to,
      page: page.value,
      size: size.value,
    };
    const response = await auditLogsApi.list(cleanParams(apiParams));
    logs.value = response?.content ?? [];
    setPageResponse(response);
  } catch (err) {
    logs.value = [];
    error.value = apiErrorMessage(err);
  } finally {
    loading.value = false;
  }
}

function reload() {
  reset();
  return loadLogs();
}

function changePage(next) {
  page.value = next;
  loadLogs();
}

onMounted(async () => {
  loadLogs();
  try {
    const codes = await auditLogsApi.actionCodes();
    actionOptions.value = (codes ?? []).map((code) => ({
      label: code,
      value: code,
    }));
  } catch {
    actionOptions.value = [];
  }
});
</script>
