import { onBeforeUnmount, reactive, ref } from 'vue';
import { ElMessage } from 'element-plus';
import { useRouter } from 'vue-router';
import { loginApi, registerApi, sendRegisterCodeApi } from '@/api/auth';
import { useUserStore } from '@/stores/user';
import { wsService } from '@/utils/ws';
const router = useRouter();
const userStore = useUserStore();
const activeTab = ref('login');
const loginLoading = ref(false);
const registerLoading = ref(false);
const codeCountdown = ref(0);
const simulatedCode = ref('');
const verifyHintText = ref('');
let timer = null;
const loginForm = reactive({
    studentId: '',
    password: ''
});
const registerForm = reactive({
    studentId: '',
    password: '',
    code: ''
});
const handleLogin = async () => {
    if (!loginForm.studentId.trim() || !loginForm.password.trim()) {
        ElMessage.warning('请输入学号和密码');
        return;
    }
    loginLoading.value = true;
    try {
        const token = await loginApi(loginForm.studentId.trim(), loginForm.password.trim());
        userStore.setUser(token, loginForm.studentId.trim(), null);
        wsService.connect();
        ElMessage.success('登录成功');
        router.push('/');
    }
    finally {
        loginLoading.value = false;
    }
};
const startCodeCountdown = (seconds) => {
    codeCountdown.value = seconds;
    if (timer) {
        clearInterval(timer);
    }
    timer = setInterval(() => {
        if (codeCountdown.value <= 1) {
            codeCountdown.value = 0;
            if (timer) {
                clearInterval(timer);
                timer = null;
            }
            return;
        }
        codeCountdown.value -= 1;
    }, 1000);
};
const sendCode = async () => {
    if (!registerForm.studentId.trim()) {
        ElMessage.warning('请先输入学号');
        return;
    }
    const res = await sendRegisterCodeApi(registerForm.studentId.trim());
    simulatedCode.value = res.code;
    verifyHintText.value = '';
    startCodeCountdown(60);
    ElMessage.success('验证码已生成（模拟）');
};
const handleRegister = async () => {
    if (!registerForm.studentId.trim() || !registerForm.password.trim() || !registerForm.code.trim()) {
        ElMessage.warning('请完整填写注册信息');
        return;
    }
    if (registerForm.password.trim().length < 6) {
        ElMessage.warning('密码长度至少 6 位');
        return;
    }
    registerLoading.value = true;
    try {
        await registerApi(registerForm.studentId.trim(), registerForm.password.trim(), registerForm.code.trim());
        ElMessage.success('注册成功，请登录');
        activeTab.value = 'login';
        loginForm.studentId = registerForm.studentId.trim();
        loginForm.password = '';
        registerForm.code = '';
        verifyHintText.value = '';
    }
    catch (error) {
        const apiError = error;
        const hint = (apiError.data ?? null);
        if (!hint) {
            return;
        }
        if (typeof hint.lockSeconds === 'number' && hint.lockSeconds > 0) {
            verifyHintText.value = `验证已锁定，请在 ${hint.lockSeconds} 秒后重试`;
            return;
        }
        if (typeof hint.remainingAttempts === 'number') {
            verifyHintText.value = `验证码错误，剩余 ${hint.remainingAttempts} 次尝试`;
        }
    }
    finally {
        registerLoading.value = false;
    }
};
onBeforeUnmount(() => {
    if (timer) {
        clearInterval(timer);
        timer = null;
    }
});
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_ctx = {};
let __VLS_components;
let __VLS_directives;
/** @type {__VLS_StyleScopedClasses['code-tip']} */ ;
// CSS variable injection 
// CSS variable injection end 
__VLS_asFunctionalElement(__VLS_intrinsicElements.div, __VLS_intrinsicElements.div)({
    ...{ class: "login-page" },
});
const __VLS_0 = {}.ElCard;
/** @type {[typeof __VLS_components.ElCard, typeof __VLS_components.elCard, typeof __VLS_components.ElCard, typeof __VLS_components.elCard, ]} */ ;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent(__VLS_0, new __VLS_0({
    ...{ class: "login-card" },
}));
const __VLS_2 = __VLS_1({
    ...{ class: "login-card" },
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
__VLS_3.slots.default;
{
    const { header: __VLS_thisSlot } = __VLS_3.slots;
    __VLS_asFunctionalElement(__VLS_intrinsicElements.div, __VLS_intrinsicElements.div)({
        ...{ class: "title" },
    });
}
const __VLS_4 = {}.ElTabs;
/** @type {[typeof __VLS_components.ElTabs, typeof __VLS_components.elTabs, typeof __VLS_components.ElTabs, typeof __VLS_components.elTabs, ]} */ ;
// @ts-ignore
const __VLS_5 = __VLS_asFunctionalComponent(__VLS_4, new __VLS_4({
    modelValue: (__VLS_ctx.activeTab),
}));
const __VLS_6 = __VLS_5({
    modelValue: (__VLS_ctx.activeTab),
}, ...__VLS_functionalComponentArgsRest(__VLS_5));
__VLS_7.slots.default;
const __VLS_8 = {}.ElTabPane;
/** @type {[typeof __VLS_components.ElTabPane, typeof __VLS_components.elTabPane, typeof __VLS_components.ElTabPane, typeof __VLS_components.elTabPane, ]} */ ;
// @ts-ignore
const __VLS_9 = __VLS_asFunctionalComponent(__VLS_8, new __VLS_8({
    label: "登录",
    name: "login",
}));
const __VLS_10 = __VLS_9({
    label: "登录",
    name: "login",
}, ...__VLS_functionalComponentArgsRest(__VLS_9));
__VLS_11.slots.default;
const __VLS_12 = {}.ElForm;
/** @type {[typeof __VLS_components.ElForm, typeof __VLS_components.elForm, typeof __VLS_components.ElForm, typeof __VLS_components.elForm, ]} */ ;
// @ts-ignore
const __VLS_13 = __VLS_asFunctionalComponent(__VLS_12, new __VLS_12({
    ...{ 'onSubmit': {} },
    model: (__VLS_ctx.loginForm),
}));
const __VLS_14 = __VLS_13({
    ...{ 'onSubmit': {} },
    model: (__VLS_ctx.loginForm),
}, ...__VLS_functionalComponentArgsRest(__VLS_13));
let __VLS_16;
let __VLS_17;
let __VLS_18;
const __VLS_19 = {
    onSubmit: () => { }
};
__VLS_15.slots.default;
const __VLS_20 = {}.ElFormItem;
/** @type {[typeof __VLS_components.ElFormItem, typeof __VLS_components.elFormItem, typeof __VLS_components.ElFormItem, typeof __VLS_components.elFormItem, ]} */ ;
// @ts-ignore
const __VLS_21 = __VLS_asFunctionalComponent(__VLS_20, new __VLS_20({
    label: "学号",
}));
const __VLS_22 = __VLS_21({
    label: "学号",
}, ...__VLS_functionalComponentArgsRest(__VLS_21));
__VLS_23.slots.default;
const __VLS_24 = {}.ElInput;
/** @type {[typeof __VLS_components.ElInput, typeof __VLS_components.elInput, ]} */ ;
// @ts-ignore
const __VLS_25 = __VLS_asFunctionalComponent(__VLS_24, new __VLS_24({
    modelValue: (__VLS_ctx.loginForm.studentId),
    placeholder: "请输入学号",
    clearable: true,
}));
const __VLS_26 = __VLS_25({
    modelValue: (__VLS_ctx.loginForm.studentId),
    placeholder: "请输入学号",
    clearable: true,
}, ...__VLS_functionalComponentArgsRest(__VLS_25));
var __VLS_23;
const __VLS_28 = {}.ElFormItem;
/** @type {[typeof __VLS_components.ElFormItem, typeof __VLS_components.elFormItem, typeof __VLS_components.ElFormItem, typeof __VLS_components.elFormItem, ]} */ ;
// @ts-ignore
const __VLS_29 = __VLS_asFunctionalComponent(__VLS_28, new __VLS_28({
    label: "密码",
}));
const __VLS_30 = __VLS_29({
    label: "密码",
}, ...__VLS_functionalComponentArgsRest(__VLS_29));
__VLS_31.slots.default;
const __VLS_32 = {}.ElInput;
/** @type {[typeof __VLS_components.ElInput, typeof __VLS_components.elInput, ]} */ ;
// @ts-ignore
const __VLS_33 = __VLS_asFunctionalComponent(__VLS_32, new __VLS_32({
    modelValue: (__VLS_ctx.loginForm.password),
    type: "password",
    showPassword: true,
    placeholder: "请输入密码",
    clearable: true,
}));
const __VLS_34 = __VLS_33({
    modelValue: (__VLS_ctx.loginForm.password),
    type: "password",
    showPassword: true,
    placeholder: "请输入密码",
    clearable: true,
}, ...__VLS_functionalComponentArgsRest(__VLS_33));
var __VLS_31;
const __VLS_36 = {}.ElButton;
/** @type {[typeof __VLS_components.ElButton, typeof __VLS_components.elButton, typeof __VLS_components.ElButton, typeof __VLS_components.elButton, ]} */ ;
// @ts-ignore
const __VLS_37 = __VLS_asFunctionalComponent(__VLS_36, new __VLS_36({
    ...{ 'onClick': {} },
    type: "primary",
    loading: (__VLS_ctx.loginLoading),
    ...{ class: "full-btn" },
}));
const __VLS_38 = __VLS_37({
    ...{ 'onClick': {} },
    type: "primary",
    loading: (__VLS_ctx.loginLoading),
    ...{ class: "full-btn" },
}, ...__VLS_functionalComponentArgsRest(__VLS_37));
let __VLS_40;
let __VLS_41;
let __VLS_42;
const __VLS_43 = {
    onClick: (__VLS_ctx.handleLogin)
};
__VLS_39.slots.default;
var __VLS_39;
var __VLS_15;
var __VLS_11;
const __VLS_44 = {}.ElTabPane;
/** @type {[typeof __VLS_components.ElTabPane, typeof __VLS_components.elTabPane, typeof __VLS_components.ElTabPane, typeof __VLS_components.elTabPane, ]} */ ;
// @ts-ignore
const __VLS_45 = __VLS_asFunctionalComponent(__VLS_44, new __VLS_44({
    label: "注册",
    name: "register",
}));
const __VLS_46 = __VLS_45({
    label: "注册",
    name: "register",
}, ...__VLS_functionalComponentArgsRest(__VLS_45));
__VLS_47.slots.default;
const __VLS_48 = {}.ElForm;
/** @type {[typeof __VLS_components.ElForm, typeof __VLS_components.elForm, typeof __VLS_components.ElForm, typeof __VLS_components.elForm, ]} */ ;
// @ts-ignore
const __VLS_49 = __VLS_asFunctionalComponent(__VLS_48, new __VLS_48({
    ...{ 'onSubmit': {} },
    model: (__VLS_ctx.registerForm),
}));
const __VLS_50 = __VLS_49({
    ...{ 'onSubmit': {} },
    model: (__VLS_ctx.registerForm),
}, ...__VLS_functionalComponentArgsRest(__VLS_49));
let __VLS_52;
let __VLS_53;
let __VLS_54;
const __VLS_55 = {
    onSubmit: () => { }
};
__VLS_51.slots.default;
const __VLS_56 = {}.ElFormItem;
/** @type {[typeof __VLS_components.ElFormItem, typeof __VLS_components.elFormItem, typeof __VLS_components.ElFormItem, typeof __VLS_components.elFormItem, ]} */ ;
// @ts-ignore
const __VLS_57 = __VLS_asFunctionalComponent(__VLS_56, new __VLS_56({
    label: "学号",
}));
const __VLS_58 = __VLS_57({
    label: "学号",
}, ...__VLS_functionalComponentArgsRest(__VLS_57));
__VLS_59.slots.default;
const __VLS_60 = {}.ElInput;
/** @type {[typeof __VLS_components.ElInput, typeof __VLS_components.elInput, ]} */ ;
// @ts-ignore
const __VLS_61 = __VLS_asFunctionalComponent(__VLS_60, new __VLS_60({
    modelValue: (__VLS_ctx.registerForm.studentId),
    placeholder: "请输入学号",
    clearable: true,
}));
const __VLS_62 = __VLS_61({
    modelValue: (__VLS_ctx.registerForm.studentId),
    placeholder: "请输入学号",
    clearable: true,
}, ...__VLS_functionalComponentArgsRest(__VLS_61));
var __VLS_59;
const __VLS_64 = {}.ElFormItem;
/** @type {[typeof __VLS_components.ElFormItem, typeof __VLS_components.elFormItem, typeof __VLS_components.ElFormItem, typeof __VLS_components.elFormItem, ]} */ ;
// @ts-ignore
const __VLS_65 = __VLS_asFunctionalComponent(__VLS_64, new __VLS_64({
    label: "密码",
}));
const __VLS_66 = __VLS_65({
    label: "密码",
}, ...__VLS_functionalComponentArgsRest(__VLS_65));
__VLS_67.slots.default;
const __VLS_68 = {}.ElInput;
/** @type {[typeof __VLS_components.ElInput, typeof __VLS_components.elInput, ]} */ ;
// @ts-ignore
const __VLS_69 = __VLS_asFunctionalComponent(__VLS_68, new __VLS_68({
    modelValue: (__VLS_ctx.registerForm.password),
    type: "password",
    showPassword: true,
    placeholder: "请设置密码（至少6位）",
    clearable: true,
}));
const __VLS_70 = __VLS_69({
    modelValue: (__VLS_ctx.registerForm.password),
    type: "password",
    showPassword: true,
    placeholder: "请设置密码（至少6位）",
    clearable: true,
}, ...__VLS_functionalComponentArgsRest(__VLS_69));
var __VLS_67;
const __VLS_72 = {}.ElFormItem;
/** @type {[typeof __VLS_components.ElFormItem, typeof __VLS_components.elFormItem, typeof __VLS_components.ElFormItem, typeof __VLS_components.elFormItem, ]} */ ;
// @ts-ignore
const __VLS_73 = __VLS_asFunctionalComponent(__VLS_72, new __VLS_72({
    label: "验证码",
}));
const __VLS_74 = __VLS_73({
    label: "验证码",
}, ...__VLS_functionalComponentArgsRest(__VLS_73));
__VLS_75.slots.default;
__VLS_asFunctionalElement(__VLS_intrinsicElements.div, __VLS_intrinsicElements.div)({
    ...{ class: "code-row" },
});
const __VLS_76 = {}.ElInput;
/** @type {[typeof __VLS_components.ElInput, typeof __VLS_components.elInput, ]} */ ;
// @ts-ignore
const __VLS_77 = __VLS_asFunctionalComponent(__VLS_76, new __VLS_76({
    modelValue: (__VLS_ctx.registerForm.code),
    placeholder: "请输入验证码",
    clearable: true,
}));
const __VLS_78 = __VLS_77({
    modelValue: (__VLS_ctx.registerForm.code),
    placeholder: "请输入验证码",
    clearable: true,
}, ...__VLS_functionalComponentArgsRest(__VLS_77));
const __VLS_80 = {}.ElButton;
/** @type {[typeof __VLS_components.ElButton, typeof __VLS_components.elButton, typeof __VLS_components.ElButton, typeof __VLS_components.elButton, ]} */ ;
// @ts-ignore
const __VLS_81 = __VLS_asFunctionalComponent(__VLS_80, new __VLS_80({
    ...{ 'onClick': {} },
    disabled: (__VLS_ctx.codeCountdown > 0),
}));
const __VLS_82 = __VLS_81({
    ...{ 'onClick': {} },
    disabled: (__VLS_ctx.codeCountdown > 0),
}, ...__VLS_functionalComponentArgsRest(__VLS_81));
let __VLS_84;
let __VLS_85;
let __VLS_86;
const __VLS_87 = {
    onClick: (__VLS_ctx.sendCode)
};
__VLS_83.slots.default;
(__VLS_ctx.codeCountdown > 0 ? `${__VLS_ctx.codeCountdown}s后重试` : '发送验证码');
var __VLS_83;
var __VLS_75;
if (__VLS_ctx.simulatedCode) {
    __VLS_asFunctionalElement(__VLS_intrinsicElements.p, __VLS_intrinsicElements.p)({
        ...{ class: "code-tip" },
    });
    (__VLS_ctx.simulatedCode);
}
if (__VLS_ctx.verifyHintText) {
    __VLS_asFunctionalElement(__VLS_intrinsicElements.p, __VLS_intrinsicElements.p)({
        ...{ class: "code-tip warn" },
    });
    (__VLS_ctx.verifyHintText);
}
const __VLS_88 = {}.ElButton;
/** @type {[typeof __VLS_components.ElButton, typeof __VLS_components.elButton, typeof __VLS_components.ElButton, typeof __VLS_components.elButton, ]} */ ;
// @ts-ignore
const __VLS_89 = __VLS_asFunctionalComponent(__VLS_88, new __VLS_88({
    ...{ 'onClick': {} },
    type: "primary",
    loading: (__VLS_ctx.registerLoading),
    ...{ class: "full-btn" },
}));
const __VLS_90 = __VLS_89({
    ...{ 'onClick': {} },
    type: "primary",
    loading: (__VLS_ctx.registerLoading),
    ...{ class: "full-btn" },
}, ...__VLS_functionalComponentArgsRest(__VLS_89));
let __VLS_92;
let __VLS_93;
let __VLS_94;
const __VLS_95 = {
    onClick: (__VLS_ctx.handleRegister)
};
__VLS_91.slots.default;
var __VLS_91;
var __VLS_51;
var __VLS_47;
var __VLS_7;
var __VLS_3;
/** @type {__VLS_StyleScopedClasses['login-page']} */ ;
/** @type {__VLS_StyleScopedClasses['login-card']} */ ;
/** @type {__VLS_StyleScopedClasses['title']} */ ;
/** @type {__VLS_StyleScopedClasses['full-btn']} */ ;
/** @type {__VLS_StyleScopedClasses['code-row']} */ ;
/** @type {__VLS_StyleScopedClasses['code-tip']} */ ;
/** @type {__VLS_StyleScopedClasses['code-tip']} */ ;
/** @type {__VLS_StyleScopedClasses['warn']} */ ;
/** @type {__VLS_StyleScopedClasses['full-btn']} */ ;
var __VLS_dollars;
const __VLS_self = (await import('vue')).defineComponent({
    setup() {
        return {
            activeTab: activeTab,
            loginLoading: loginLoading,
            registerLoading: registerLoading,
            codeCountdown: codeCountdown,
            simulatedCode: simulatedCode,
            verifyHintText: verifyHintText,
            loginForm: loginForm,
            registerForm: registerForm,
            handleLogin: handleLogin,
            sendCode: sendCode,
            handleRegister: handleRegister,
        };
    },
});
export default (await import('vue')).defineComponent({
    setup() {
        return {};
    },
});
; /* PartiallyEnd: #4569/main.vue */
//# sourceMappingURL=LoginView.vue.js.map