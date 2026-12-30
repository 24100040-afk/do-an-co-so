<template>
  <DashboardLayout title="Hồ sơ cá nhân" :items="[]">
    <div class="mx-auto max-w-2xl space-y-6">
      <!-- Form thông tin tài khoản -->
      <form
        class="rounded-md border border-slate-200 bg-white p-6 shadow-sm"
        @submit.prevent="submit"
      >
        <h1 class="text-2xl font-bold text-slate-950">Thông tin tài khoản</h1>
        <div class="mt-6 grid gap-4 sm:grid-cols-2">
          <BaseInput
            id="profile-full-name"
            v-model="form.fullName"
            label="Họ tên"
            required
          />
          <BaseInput
            id="profile-phone"
            v-model="form.phone"
            label="Số điện thoại"
          />
          <BaseInput
            id="profile-email"
            v-model="form.email"
            label="Email"
            type="email"
            required
          />
        </div>
        <p
          v-if="error"
          class="mt-4 rounded-md bg-red-50 px-3 py-2 text-sm text-red-700"
        >
          {{ error }}
        </p>
        <p
          v-if="success"
          class="mt-4 rounded-md bg-emerald-50 px-3 py-2 text-sm text-emerald-700"
        >
          {{ success }}
        </p>
        <div class="mt-6 flex justify-end">
          <BaseButton
            type="submit"
            :loading="loading"
            icon="fa-solid fa-floppy-disk"
            >Lưu thay đổi</BaseButton
          >
        </div>
      </form>

      <!-- Khung Xác thực 2 lớp (2FA / TOTP) -->
      <section
        class="rounded-md border border-slate-200 bg-white p-6 shadow-sm"
      >
        <div class="flex flex-wrap items-start justify-between gap-4">
          <div>
            <h2
              class="flex items-center gap-2 text-lg font-bold text-slate-950"
            >
              <i
                class="fa-solid fa-shield-halved text-primary-600"
                aria-hidden="true"
              ></i>
              Xác thực 2 lớp (2FA / OTP)
            </h2>
            <p class="mt-1 text-sm text-slate-600">
              Bảo vệ tài khoản bằng mã OTP 6 chữ số từ ứng dụng Google
              Authenticator hoặc Authy.
            </p>
          </div>
          <span
            class="inline-flex items-center rounded-full px-3 py-1 text-xs font-semibold"
            :class="
              twoFa.enabled
                ? 'bg-emerald-100 text-emerald-800'
                : 'bg-slate-100 text-slate-700'
            "
          >
            {{ twoFa.enabled ? "Đã bật" : "Chưa bật" }}
          </span>
        </div>

        <p
          v-if="twoFaError"
          class="mt-4 rounded-md bg-red-50 px-3 py-2 text-sm text-red-700"
        >
          {{ twoFaError }}
        </p>
        <p
          v-if="twoFaSuccess"
          class="mt-4 rounded-md bg-emerald-50 px-3 py-2 text-sm text-emerald-700"
        >
          {{ twoFaSuccess }}
        </p>

        <!-- Trạng thái chưa bật & chưa bấm thiết lập -->
        <div v-if="!twoFa.enabled && !twoFa.secretKey" class="mt-5">
          <BaseButton
            type="button"
            :loading="twoFaLoading"
            icon="fa-solid fa-key"
            @click="startTwoFaSetup"
          >
            Thiết lập 2FA ngay
          </BaseButton>
        </div>

        <!-- Bước quét mã QR / nhập mã OTP để bật 2FA -->
        <div
          v-else-if="!twoFa.enabled && twoFa.secretKey"
          class="mt-5 space-y-4 rounded-md border border-slate-200 bg-slate-50 p-4"
        >
          <p class="text-sm text-slate-700">
            1. Mở ứng dụng <strong>Google Authenticator</strong> hoặc
            <strong>Authy</strong>, chọn <em>Quét mã QR</em> bên dưới (hoặc
            <em>Nhập khóa thiết lập</em> thủ công):
          </p>

          <!-- Hiển thị mã QR -->
          <div
            v-if="qrCodeDataUrl"
            class="flex flex-col items-center rounded-md border border-slate-200 bg-white p-4 sm:w-fit"
          >
            <img
              :src="qrCodeDataUrl"
              alt="Mã QR thiết lập 2FA"
              class="h-44 w-44"
            />
            <p class="mt-2 text-xs text-slate-500">
              Quét mã bằng Google Authenticator hoặc Authy
            </p>
          </div>

          <div class="flex flex-wrap items-center gap-2">
            <span class="text-xs text-slate-500">Mã bí mật (nhập tay):</span>
            <code
              class="rounded border border-slate-300 bg-white px-3 py-1.5 font-mono text-sm font-semibold text-slate-900"
            >
              {{ twoFa.secretKey }}
            </code>
          </div>

          <div class="max-w-xs">
            <BaseInput
              id="twofa-enable-code"
              v-model="twoFaCode"
              label="2. Nhập mã OTP 6 chữ số để kích hoạt"
              placeholder="Ví dụ: 123456"
              maxlength="6"
            />
          </div>
          <div class="flex flex-wrap gap-2">
            <BaseButton
              type="button"
              :loading="twoFaLoading"
              icon="fa-solid fa-check"
              @click="enableTwoFa"
            >
              Xác nhận bật 2FA
            </BaseButton>
            <BaseButton
              type="button"
              variant="secondary"
              @click="cancelTwoFaSetup"
              >Hủy</BaseButton
            >
          </div>
        </div>

        <!-- Bước nhập mã OTP để tắt 2FA -->
        <div
          v-else
          class="mt-5 space-y-4 rounded-md border border-amber-200 bg-amber-50/60 p-4"
        >
          <div class="max-w-xs">
            <BaseInput
              id="twofa-disable-code"
              v-model="twoFaCode"
              label="Nhập mã OTP 6 chữ số để tắt 2FA"
              placeholder="Ví dụ: 123456"
              maxlength="6"
            />
          </div>
          <BaseButton
            type="button"
            :loading="twoFaLoading"
            variant="danger"
            icon="fa-solid fa-ban"
            @click="disableTwoFa"
          >
            Tắt xác thực 2 lớp
          </BaseButton>
        </div>
      </section>
    </div>
  </DashboardLayout>
</template>

<script setup>
import { onMounted, reactive, ref } from "vue";
import QRCode from "qrcode";
import BaseButton from "@/components/ui/BaseButton.vue";
import BaseInput from "@/components/ui/BaseInput.vue";
import DashboardLayout from "@/layouts/DashboardLayout.vue";
import { usersApi } from "@/api/users";
import http from "@/api/http";
import { apiErrorMessage } from "@/utils/apiErrorMessage";

const form = reactive({ fullName: "", phone: "", email: "" });
const loading = ref(false);
const error = ref("");
const success = ref("");

const twoFa = reactive({ enabled: false, secretKey: "", otpAuthUrl: "" });
const qrCodeDataUrl = ref("");
const twoFaCode = ref("");
const twoFaLoading = ref(false);
const twoFaError = ref("");
const twoFaSuccess = ref("");

function cancelTwoFaSetup() {
  twoFa.secretKey = "";
  twoFa.otpAuthUrl = "";
  qrCodeDataUrl.value = "";
  twoFaCode.value = "";
}

async function loadTwoFaStatus() {
  try {
    const res = await http.get("/auth/2fa/status");
    const data = res?.data ?? res;
    twoFa.enabled = Boolean(data?.enabled);
  } catch {
    twoFa.enabled = false;
  }
}

async function startTwoFaSetup() {
  twoFaLoading.value = true;
  twoFaError.value = "";
  twoFaSuccess.value = "";
  qrCodeDataUrl.value = "";
  try {
    const res = await http.post("/auth/2fa/setup");
    const data = res?.data ?? res;
    twoFa.secretKey = data?.secretKey || "";
    twoFa.otpAuthUrl = data?.otpAuthUrl || "";
    twoFaCode.value = "";

    if (twoFa.otpAuthUrl) {
      qrCodeDataUrl.value = await QRCode.toDataURL(twoFa.otpAuthUrl, {
        width: 200,
        margin: 1,
      });
    }
  } catch (err) {
    twoFaError.value = apiErrorMessage(err);
  } finally {
    twoFaLoading.value = false;
  }
}

async function enableTwoFa() {
  twoFaLoading.value = true;
  twoFaError.value = "";
  twoFaSuccess.value = "";
  try {
    const res = await http.post("/auth/2fa/enable", {
      code: twoFaCode.value.trim(),
    });
    const data = res?.data ?? res;
    twoFa.enabled = true;
    twoFa.secretKey = "";
    twoFa.otpAuthUrl = "";
    qrCodeDataUrl.value = "";
    twoFaCode.value = "";
    twoFaSuccess.value =
      data?.message || "Đã bật xác thực 2 lớp (2FA) thành công.";
  } catch (err) {
    twoFaError.value = apiErrorMessage(err);
  } finally {
    twoFaLoading.value = false;
  }
}

async function disableTwoFa() {
  twoFaLoading.value = true;
  twoFaError.value = "";
  twoFaSuccess.value = "";
  try {
    const res = await http.post("/auth/2fa/disable", {
      code: twoFaCode.value.trim(),
    });
    const data = res?.data ?? res;
    twoFa.enabled = false;
    twoFaCode.value = "";
    twoFaSuccess.value = data?.message || "Đã tắt xác thực 2 lớp (2FA).";
  } catch (err) {
    twoFaError.value = apiErrorMessage(err);
  } finally {
    twoFaLoading.value = false;
  }
}

onMounted(async () => {
  try {
    const profile = await usersApi.me();
    Object.assign(form, {
      fullName: profile.fullName || "",
      phone: profile.phone || "",
      email: profile.email || "",
    });
  } catch (err) {
    error.value = apiErrorMessage(err);
  }
  loadTwoFaStatus();
});

const submit = async () => {
  if (loading.value) return;
  loading.value = true;
  error.value = "";
  success.value = "";
  try {
    await usersApi.updateMe({ ...form });
    success.value = "Đã lưu hồ sơ.";
  } catch (err) {
    error.value = apiErrorMessage(err);
  } finally {
    loading.value = false;
  }
};
</script>
