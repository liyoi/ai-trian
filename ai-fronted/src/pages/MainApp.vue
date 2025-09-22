<script setup lang="ts">
import { Bubble } from 'ant-design-x-vue';
import { UserOutlined } from '@ant-design/icons-vue';
import {Flex, Avatar, theme, Space, Typography,} from 'ant-design-vue';
import {CSSProperties, onBeforeUnmount, onMounted, onWatcherCleanup, watch} from 'vue';
import { computed, h, ref } from 'vue';
import { CloudUploadOutlined, LinkOutlined } from '@ant-design/icons-vue';
import { message, Button, Switch, type UploadFile } from 'ant-design-vue';
import { Attachments, Sender } from 'ant-design-x-vue';
import markdownit from 'markdown-it';

// defineOptions({ name: 'AXBubbleAvatarAndPlacementSetup' });
defineOptions({ name: 'AXAttachmentBasic' });

// #markdown渲染组件
const md = markdownit({ html: true, breaks: true });
const renderMarkdown: BubbleProps['messageRender'] = (content) =>
    h(Typography, null, {
      default: () => h('div', { innerHTML: md.render(content) }),
    });

// 对话框组件
const fooAvatar: CSSProperties = {
  color: '#f56a00',
  backgroundColor: '#fde3cf',
};

const barAvatar: CSSProperties = {
  color: '#fff',
  backgroundColor: '#87d068',
};

const hideAvatar: CSSProperties = {
  visibility: 'hidden',
};

// 输入框组件
const fullScreenDrop = ref(false);
const customContent = ref(true);
const divRef = ref<HTMLDivElement>();
const [messageApi, contextHolder] = message.useMessage();
const handleChange = async ({ file }: { file: UploadFile }) => {
  const formData = new FormData();
  formData.append('file', file as any); // UploadFile 与 File 类型兼容即可

  try {
    await uploadFile(formData)
    messageApi.success(`Upload success: ${file.name}`);
  } catch (error) {
    console.error(error);
    messageApi.error(`Upload failed: ${file.name}`);
  }
};

const getDropContainer = () => (fullScreenDrop.value ? document.body : divRef.value);

const attachmentsNode = computed(() => h(Attachments, {
  beforeUpload: () => false,
  onChange: handleChange,
  placeholder: {
    icon: h(CloudUploadOutlined),
    title: 'Drag & Drop files here',
    description: 'Support file type: image, video, audio, document, etc.',
  },
  children: customContent.value && h(Button, { type: 'text', icon: h(LinkOutlined) }),
  getDropContainer,
}));


const value = ref('Hello? this is X!');
const loading = ref<boolean>(false);

const history =ref([])

history.value.push({
  placement:"start",
  content:"你需要问什么问题？",
  a:h(UserOutlined),
  isHideAvatar:false,

})


// Mock send message
watch(loading, () => {
  if (loading.value) {
    const timer = setTimeout(() => {
      loading.value = false;
      messageApi.success('Send message successfully!');
    }, 3000);
    onWatcherCleanup(() => {
      clearTimeout(timer);
    })
  }
});


import {chatWithLoveApp, chatWithRag, uploadFile} from "../api/index.js"
const router = useRouter()
const messages = ref([])
const chatId = ref('')
const connectionStatus = ref('disconnected')
let eventSource = null

// 生成随机会话ID
const generateChatId = () => {
  return 'love_' + Math.random().toString(36).substring(2, 10)
}

// 添加消息到列表
const addMessage = (content, isUser) => {
  messages.value.push({
    content,
    isUser,
    time: new Date().getTime(),
    chatId:chatId.value
  })
}

// 发送消息
const sendMessage = (message) => {
  addMessage(message, true)

  // 连接SSE
  if (eventSource) {
    eventSource.close()
  }

  // 创建一个空的AI回复消息
  const aiMessageIndex = messages.value.length
  addMessage('', false)

  connectionStatus.value = 'connecting'
  eventSource = chatWithLoveApp(message, chatId.value)

  // 监听SSE消息
  eventSource.onmessage = (event) => {
    const data = event.data
    if (data && data !== '[DONE]') {
      // 更新最新的AI消息内容，而不是创建新消息
      if (aiMessageIndex < messages.value.length) {
        messages.value[aiMessageIndex].content += data
      }
    }

    if (data === '[DONE]') {
      connectionStatus.value = 'disconnected'
      eventSource.close()
    }
  }

  // 监听SSE错误
  eventSource.onerror = (error) => {
    console.error('SSE Error:', error)
    connectionStatus.value = 'error'
    eventSource.close()
  }
}

// 返回主页
const goBack = () => {
  router.push('/')
}

// 页面加载时添加欢迎消息
onMounted(() => {
  // 生成聊天ID
  chatId.value = generateChatId()

  // 添加欢迎消息
  addMessage('欢迎使用AI Agent，我会尽力给予帮助和建议。', false)

  // chatWithRag("帮我用rag检索出相应的问题答案:我要咨询恋爱问题",chatId.value)
})

// 组件销毁前关闭SSE连接
onBeforeUnmount(() => {
  if (eventSource) {
    eventSource.close()
  }
})

const headerStyle: CSSProperties = {
  textAlign: 'center',
  color: '#fff',
  height: 64,
  paddingInline: 50,
  lineHeight: '64px',
  backgroundColor: '#7dbcea',
};

const contentStyle: CSSProperties = {
  textAlign: 'center',
  minHeight: 120,
  lineHeight: '120px',
  color: '#fff',
  // backgroundColor: '#108ee9',
};

const siderStyle: CSSProperties = {
  textAlign: 'center',
  height:"100%",
  lineHeight: '1rem',
  color: '#fff',
  backgroundColor: 'var(--gray-100)',
  maxWidth:'224px',
  flex:'0 0 224px'

};

const footerStyle: CSSProperties = {
  textAlign: 'center',
  color: '#fff',
  backgroundColor: '#7dbcea',
};

import { Conversations, type ConversationsProps } from 'ant-design-x-vue';
import { CommentOutlined } from '@ant-design/icons-vue';
import {useRouter} from "vue-router";
import {BubbleProps} from "@ant-design/x";

// 对话管理组件
const items: ConversationsProps['items'] = Array.from({ length: 20 }).map((_, index) => {
  const timestamp = index <= 3 ? 1732204800000 : 1732204800000 - 60 * 60 * 24;

  return {
    key: `item${index + 1}`,
    id:chatId.value,
    label: `Conversation ${timestamp + index * 60 * 60}`,
    timestamp: timestamp + index * 60 * 60,
    group: index <= 3 ? '今天' : '明天',
  };
});

const { token } = theme.useToken();

// Customize the style of the container
const style = computed(() => ({
  // width: '272px',
  // background: token.value.colorBgContainer,
  borderRadius: token.value.borderRadius,
  maxHeight: '60vh'
}));

const groupable: ConversationsProps['groupable'] = {
  sort(a, b) {
    if (a === b) return 0;

    return a === 'Today' ? -1 : 1;
  },
  title: (group, { components: { GroupTitle } }) =>
      group ? h(
          GroupTitle,
          null,
          () => [h(Space, null, () => [h(CommentOutlined), h('span', null, group)])]
      ) : h(GroupTitle),
};
</script>

<template>
<!--  <a-space direction="vertical" :style="{ width: '100%' }" :size="[0, 48]">-->
    <a-layout style="display: flex;height: 100%; ">
      <a-layout-sider :style="siderStyle" :collapsible="true">
        <Conversations
          :style="style"
          :groupable="groupable"
          default-active-key="item1"
          :items="items"
      />
      </a-layout-sider>
      <a-layout style="width: 100%;padding-left: 20px;padding-right: 20px;height: 100%;">
        <a-layout-header :style="headerStyle">Header</a-layout-header>
        <a-layout-content style="width: 100%;" :style="contentStyle">
          <div style="max-width: 800px;margin-left: auto;margin-right: auto;">
            <Flex
                gap="middle"
                vertical
            >
              <Bubble
                  placement="start"
                  content="Good morning, how are you?"
                  :avatar="{ icon: h(UserOutlined), style: fooAvatar }"
              />
              <Bubble
                  placement="start"
                  content="What a beautiful day!"
                  :styles="{ avatar: hideAvatar }"
                  :avatar="{}"
              />
              <Bubble
                  placement="end"
                  content="Hi, good morning, I'm fine!"
              >
                <template #avatar>
                  <Avatar
                      :icon="h(UserOutlined)"
                      :style="barAvatar"
                  />
                </template>
              </Bubble>
              <Bubble
                  placement="end"
                  content="Thank you!"
                  :styles="{ avatar: hideAvatar }"
                  :avatar="{}"
              />
              <Bubble v-for="history_ in history"
                      :placement="history_['placement']"
                      :content="history_['content']"
                      :avatar="{icon: history_['a']}"
              >

              </Bubble>
              <Bubble style="text-align: start" v-for="message in messages"
                      :placement="message['isUser']?'end':'start'"
                      :content="message['content']"
                      :messageRender="renderMarkdown"

                      :avatar="message['isUser']?{icon: h(UserOutlined)}:{icon: h(UserOutlined), style: fooAvatar }"
              >

              </Bubble>
            </Flex>
            <contextHolder />
            <div ref="divRef">
              <Flex
                  vertical
                  gap="middle"
                  align="flex-start"
              >
                <Sender
                    v-model:value="value"
                    style="line-height: 1rem;"
                    :loading="loading"
                    :prefix="attachmentsNode"
                    @submit="() => {
                      loading = true
                      let index = items.length
                      let timestamp= Date.now()
                      // let new_item = {
                      //   key: `item${index + 1}`,
                      //   label: `Conversation ${timestamp}`,
                      //   timestamp: timestamp,
                      //   group: '刚刚',
                      // }
                      // items=[new_item,...items]

                      // let new_bubble={
                      //     placement:'start',
                      //     content:value,
                      //     a:h(UserOutlined),
                      //     isHideAvatar:false,
                      // }
                      // history=[...history, new_bubble]
                      try{
                        sendMessage(value)
                      }catch (e) {
                        loading = false
                        messageApi.error('Send message error!');
                      }


                      value = '';

                      messageApi.info('Send message!');


                    }"
                    @cancel="() => {
                      loading = false
                      messageApi.error('Cancel sending!');
                    }"
                />
                <!--        <Switch-->
                <!--            v-model:checked="fullScreenDrop"-->
                <!--            checked-children="Full screen drop"-->
                <!--            un-checked-children="Full screen drop"-->
                <!--        />-->

                <!--        <Switch-->
                <!--            v-model:checked="customContent"-->
                <!--            checked-children="use default content"-->
                <!--            un-checked-children="custom content"-->
                <!--        />-->
              </Flex>
            </div>
          </div>
        </a-layout-content>
        <a-layout-footer :style="footerStyle">Footer</a-layout-footer>
      </a-layout>
    </a-layout>
<!--  </a-space>-->

</template>