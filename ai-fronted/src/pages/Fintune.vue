<template>
  <a-card class="form-container" bordered>
    <!-- 基本信息 -->
    <h3>基本信息</h3>
    <a-form
        :model="form"
        layout="vertical"
        @finish="handleSubmit"
    >
      <!-- 模型名称 -->
      <a-form-item
          label="模型名称"
          name="modelName"
          :rules="[{ required: true, message: '请输入模型名称' }]"
      >
        <a-input
            v-model:value="form.modelName"
            placeholder="请输入名称，不超过50个字"
            :maxlength="50"
        />
      </a-form-item>

      <!-- 模型类型 -->
      <a-form-item
          label="模型类型"
          name="modelType"
          :rules="[{ required: true, message: '请选择模型类型' }]"
      >
        <a-checkbox-group v-model:value="form.modelType"  style="display: flex;flex-wrap: wrap;justify-content: space-evenly"
                          @change="onCheckboxChange">
          <a-checkbox ref="check_box_1" value="dialogue" class="no-box" style="display: flex;align-items: center;">
            <a-space class="a-space-full-width" size="small" align="center" style="width: 100%">
              <div class="ant-checkbox-wrapper-1" style="width: 100%">
                <img alt="" src=""/>
                <span class="big_text">
                  文本对话模型
                </span>
              </div>
            </a-space>
          </a-checkbox>
          <a-checkbox ref="check_box_2" value="generation" class="no-box" style="display: flex;align-items: center;">
            <a-space class="a-space-full-width" size="small" align="center" style="width: 100%">
              <div class="ant-checkbox-wrapper-1" style="width: 100%">
                <img alt="" src=""/>
                <span class="big_text">
                  文生图模型
                </span>
              </div>
            </a-space>
          </a-checkbox>
          <a-checkbox ref="check_box_3" value="image" class="no-box" style="display: flex;align-items: center;">
            <a-space class="a-space-full-width" size="small" align="center" style="width: 100%">
              <div class="ant-checkbox-wrapper-1" style="width: 100%">
                <img alt="" src=""/>
                <span class="big_text">
                  图像分类模型
                </span>
              </div>
            </a-space>
          </a-checkbox>
          <a-checkbox ref="check_box_4" value="classification" class="no-box" style="display: flex;align-items: center;">
            <a-space class="a-space-full-width" size="small" align="center" style="width: 100%">
              <div class="ant-checkbox-wrapper-1" style="width: 100%">
                <img alt="" src=""/>
                <span class="big_text">
                  文本分类模型(BERT)
                </span>
              </div>
            </a-space>
          </a-checkbox>
        </a-checkbox-group>
        <a-radio-group v-model:value="form.modelType" button-style="solid">
          <a-radio-button value="dialogue">
            文本对话模型
          </a-radio-button>
          <a-radio-button value="generation">文生图模型</a-radio-button>
          <a-radio-button value="image">图像分类模型</a-radio-button>
          <a-radio-button value="classification">文本分类模型(BERT)</a-radio-button>
        </a-radio-group>
      </a-form-item>

      <!-- 基础模型 -->
      <a-form-item
          label="基础模型"
          name="baseModel"
          :rules="[{ required: true, message: '请选择基础模型' }]"
      >
        <a-select style="text-align: start;" v-model:value="form.baseModel" placeholder="请选择基础模型">
          <a-select-option v-for="model_name in model_list" :value="model_name">{{ model_name }}</a-select-option>
        </a-select>
      </a-form-item>

      <!-- 模型描述 -->
      <a-form-item label="模型描述" name="description">
        <a-textarea
            v-model:value="form.description"
            rows="3"
            :maxlength="300"
            placeholder="请输入描述，不超过300字"
        />
      </a-form-item>

      <a-divider />

      <!-- 任务信息 -->
      <h3>任务信息</h3>

      <a-form-item
          label="任务名称"
          name="taskName"
          :rules="[{ required: true, message: '请输入任务名称' }]"
      >
        <a-input
            v-model:value="form.taskName"
            placeholder="请输入任务名称"
        />
      </a-form-item>

      <a-row :gutter="16">
        <!-- 训练方式 -->
        <a-col :span="12">
          <a-form-item
              label="训练方式"
              name="trainMode"
              :rules="[{ required: true, message: '请选择训练方式' }]"
          >
            <a-select v-model:value="form.trainMode">
              <a-select-option value="zero">零代码精调</a-select-option>
              <a-select-option value="custom">自定义训练</a-select-option>
            </a-select>
          </a-form-item>
        </a-col>
        <!-- 训练方法 -->
        <a-col :span="12">
          <a-form-item
              label="训练方法"
              name="trainMethod"
              :rules="[{ required: true, message: '请选择训练方法' }]"
          >
            <a-select v-model:value="form.trainMethod">
              <a-select-option value="full">全量精调</a-select-option>
              <a-select-option value="lora">LoRA 微调</a-select-option>
            </a-select>
          </a-form-item>
        </a-col>
      </a-row>
      <!-- 备注 -->
      <a-form-item label="备注" name="remark">
        <a-textarea
            v-model:value="form.remark"
            rows="3"
            :maxlength="300"
            placeholder="请输入备注"
        />
      </a-form-item>

      <a-divider />

      <!-- 数据配置 -->
      <h3>数据配置</h3>

      <a-form-item label="训练集" name="dataset" :rules="[{ required: true, message: '请选择训练集' }]">
        <a-select style="text-align: start;" v-model:value="form.dataset" placeholder="请选择训练集">
          <a-select-option value="dataset1">训练集1</a-select-option>
          <a-select-option value="dataset2">训练集2</a-select-option>
        </a-select>
      </a-form-item>

      <a-form-item label="测试占比" name="testRatio">
        <a-input-number

            v-model:value="form.testRatio"
            :min="0"
            :max="100"
            addon-after="%"
            style="width: 150px; display: flex;flex-direction: row;"
        />
      </a-form-item>

      <a-divider />

      <!-- 参数配置 -->
      <h3>参数配置</h3>

      <a-row :gutter="16">
        <a-col :span="12">
          <a-form-item label="学习率" name="learningRate" :rules="[{ required: true, message: '请输入学习率' }]">
            <template #label>
              <span>
                学习率
                <a-tooltip title="学习率决定参数更新的步长大小">
                  <QuestionCircleOutlined style="margin-left: 4px; color: #999;" />
                </a-tooltip>
              </span>
            </template>
            <a-input-number v-model:value="form.learningRate" :step="0.0001" style="width: 100%" />
          </a-form-item>
        </a-col>

        <a-col :span="12">
          <a-form-item label="训练次数" name="epochs" :rules="[{ required: true, message: '请输入训练次数' }]">
            <a-input-number v-model:value="form.epochs" :min="1" style="width: 100%" />
          </a-form-item>
        </a-col>
      </a-row>

      <a-row :gutter="16">
        <a-col :span="12">
          <a-form-item label="输入序列的最大长度" name="maxSeqLen">
            <a-input-number v-model:value="form.maxSeqLen" :min="1" style="width: 100%" />
          </a-form-item>
        </a-col>


        <a-col :span="12">
          <a-form-item label="数值精度" name="precision">
            <a-select v-model:value="form.precision">
              <a-select-option value="fp32">fp32</a-select-option>
              <a-select-option value="bf16">bf16</a-select-option>
              <a-select-option value="fp16">fp16</a-select-option>
            </a-select>
          </a-form-item>
        </a-col>
      </a-row>

      <a-row :gutter="16">
        <a-col :span="12">
          <a-form-item  label="Galore特性" name="galore">
            <a-switch style="margin-left: 0; display: flex;flex-direction: row;" v-model:checked="form.galore" />
          </a-form-item>
        </a-col>
        <a-col :span="12">
          <a-form-item  label="BAdam特性" name="badam">
            <a-switch style="display: flex;flex-direction: row;" v-model:checked="form.badam" />
          </a-form-item>
        </a-col>

      </a-row>

      <!-- 提交按钮 -->
      <a-form-item>
        <a-button type="primary" html-type="submit">提交</a-button>
      </a-form-item>
    </a-form>
  </a-card>
</template>

<script lang="ts">
import { defineComponent } from "vue";
import { QuestionCircleOutlined, SearchOutlined } from "@ant-design/icons-vue";
import {chatWithLoveApp, finetuneOnServer} from "../api/index.js"

// import {} from "@api/"
export default defineComponent({
  name: "ModelConfigForm",
  components: {
    QuestionCircleOutlined, SearchOutlined
  },
  data() {
    return {
      model_type:[
        {
          label:"文生图模型",
        }
      ],
      // check_box_1:null,
      model_list:[
          "Qwen3-1.7B",
          "Qwen3-7B"
      ],
      form: {
        modelName: "",
        modelType: "dialogue",
        baseModel: "qwen3-1.7b",
        description: "",
        taskName: "V1.0",
        trainMode: "zero",
        trainMethod: "full",
        remark: "",
        dataset: "",
        testRatio: 10,
        learningRate: 0.0001,
        epochs: 5,
        maxSeqLen: 2048,
        badam: false,
        galore: false,
        precision: "bf16",
      },
      connectionStatus: "disconnected",
      message:"",
    };
  },
  mounted() {

    // let eventSource = chatWithLoveApp("请介绍量子存储", "kkkffff")
    //
    // // 监听SSE消息
    // eventSource.onmessage = (event) => {
    //   const data = event.data
    //   if (data && data !== '[DONE]') {
    //     // 更新最新的AI消息内容，而不是创建新消息
    //     this.message+=data
    //     console.log(this.message)
    //     // if (aiMessageIndex < messages.value.length) {
    //     //   messages.value[aiMessageIndex].content += data
    //     // }
    //   }
    //
    //   if (data === '[DONE]') {
    //     this.connectionStatus = 'disconnected'
    //     eventSource.close()
    //   }
    // }
    //
    // // 监听SSE错误
    // eventSource.onerror = (error) => {
    //   console.error('SSE Error:', error)
    //   this.connectionStatus = 'error'
    //   eventSource.close()
    // }
  },
  methods: {
    onCheckboxChange(checkedValues: string[]) {
      if (checkedValues.length > 1) {
        // 只保留最后一个
        this.form.modelType = [checkedValues[checkedValues.length - 1]]
      }
    },
    handleSubmit() {
      finetuneOnServer(this.form).then(e=>{
        if(200<=e.status && e.status<300){
          console.log("提交的表单数据: ", this.form);
        }

      }).catch(e=>{

      })

    },
  },
});
</script>

<style scoped>
.form-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 24px;
  background: #fff;
}

.no-box .ant-checkbox {
  display: none;  /* 隐藏掉前面的框 */
}
.no-box{
  margin-bottom: 2%;
  width: 40%;
}

::v-deep(.no-box) span:not(.ant-checkbox) {
  flex: 1;
}


::v-deep(.a-space-full-width) div {
  width: 100%;
}


.ant-checkbox-wrapper-1{
  border: 1px solid #3c6eff;
  color: rgba(0, 0, 0, 0.88);
  line-height: 1.5714285714285714;
  list-style: none;
  font-family: -apple-system,BlinkMacSystemFont,'Segoe UI',Roboto,'Helvetica Neue',Arial,'Noto Sans',sans-serif,'Apple Color Emoji','Segoe UI Emoji','Segoe UI Symbol','Noto Color Emoji';
  font-size: 14px;
  --ant-display: flex;
  cursor: pointer;
  margin: 0;
  scrollbar-width: auto;
  scrollbar-color: auto;
  box-sizing: border-box;

  border-radius: 12px;
  padding: 16px 24px;
}

.big_text{
  list-style: none;
  font-family: -apple-system,BlinkMacSystemFont,'Segoe UI',Roboto,'Helvetica Neue',Arial,'Noto Sans',sans-serif,'Apple Color Emoji','Segoe UI Emoji','Segoe UI Symbol','Noto Color Emoji';
  --ant-display: flex;
  cursor: pointer;
  user-select: none;
  font-size: 16px;
  font-weight: 600;
  color: #000c;
  line-height: 32px;
  margin: 0;
  padding: 0;
  scrollbar-width: auto;
  scrollbar-color: auto;
  box-sizing: border-box;
}
</style>