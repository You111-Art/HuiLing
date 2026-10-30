// appointment.js
Page({
  data: {
    // 表单数据
    serviceTypeIndex: -1,
    serviceTypes: ['居家养老', '社区养老', '机构养老', '医养结合'],
    
    institutionIndex: -1,
    institutions: [
      { id: 1, name: '阳光老年公寓', type: '综合型' },
      { id: 2, name: '康宁养老中心', type: '医养结合' },
      { id: 3, name: '幸福晚年之家', type: '社区型' }
    ],
    
    date: '',
    time: '',
    startDate: '',
    endDate: '',
    
    name: '',
    phone: '',
    address: '',
    
    elderName: '',
    elderAge: '',
    gender: 'male',
    
    healthStatusIndex: -1,
    healthStatus: ['健康', '轻度失能', '中度失能', '重度失能'],
    
    remark: '',
    remarkLength: 0
  },

  onLoad(options) {
    // 初始化日期范围
    // 获取开始日期（今天）
    const today = new Date();
    const startYear = today.getFullYear();
    const startMonth = (today.getMonth() + 1).toString().padStart(2, '0');
    const startDay = today.getDate().toString().padStart(2, '0');
    const startDate = `${startYear}-${startMonth}-${startDay}`;
    
    // 获取结束日期（3个月后）
    const endDate = new Date();
    endDate.setMonth(endDate.getMonth() + 3);
    const endYear = endDate.getFullYear();
    const endMonth = (endDate.getMonth() + 1).toString().padStart(2, '0');
    const endDay = endDate.getDate().toString().padStart(2, '0');
    const endDateStr = `${endYear}-${endMonth}-${endDay}`;
    
    // 设置默认日期为明天
    const tomorrow = new Date();
    tomorrow.setDate(tomorrow.getDate() + 1);
    const year = tomorrow.getFullYear();
    const month = (tomorrow.getMonth() + 1).toString().padStart(2, '0');
    const day = tomorrow.getDate().toString().padStart(2, '0');
    const defaultDate = `${year}-${month}-${day}`;
    
    this.setData({
      startDate: startDate,
      endDate: endDateStr,
      date: defaultDate
    });
    
    // 如果有传入的机构ID，自动选择对应机构
    if (options.institutionId) {
      const index = this.data.institutions.findIndex(item => item.id == options.institutionId);
      if (index !== -1) {
        this.setData({
          institutionIndex: index
        });
      }
    }
    
    // 如果有传入的服务类型，自动选择对应类型
    if (options.serviceType) {
      const index = this.data.serviceTypes.indexOf(options.serviceType);
      if (index !== -1) {
        this.setData({
          serviceTypeIndex: index
        });
      }
    }
  },
  
  // 获取开始日期（今天）
  getStartDate() {
    const today = new Date();
    const year = today.getFullYear();
    const month = (today.getMonth() + 1).toString().padStart(2, '0');
    const day = today.getDate().toString().padStart(2, '0');
    return `${year}-${month}-${day}`;
  },
  
  // 获取结束日期（3个月后）
  getEndDate() {
    const endDate = new Date();
    endDate.setMonth(endDate.getMonth() + 3);
    const year = endDate.getFullYear();
    const month = (endDate.getMonth() + 1).toString().padStart(2, '0');
    const day = endDate.getDate().toString().padStart(2, '0');
    return `${year}-${month}-${day}`;
  },
  
  // 返回养老服务主页面
  navigateBack() {
    // 显示返回提示
    wx.showLoading({
      title: '返回中...',
      mask: true
    });
    
    // 短暂延迟后返回，确保页面平滑过渡
    setTimeout(() => {
      wx.hideLoading();
      // 使用 redirectTo 替换当前页面，避免空白和页面栈堆积
      wx.redirectTo({
        url: '../elderly-care'
      });
    }, 300);
  },
  
  // 服务类型选择
  bindServiceTypeChange(e) {
    this.setData({
      serviceTypeIndex: parseInt(e.detail.value)
    });
  },
  
  // 服务机构选择
  bindInstitutionChange(e) {
    this.setData({
      institutionIndex: parseInt(e.detail.value)
    });
  },
  
  // 日期选择
  bindDateChange(e) {
    this.setData({
      date: e.detail.value
    });
  },
  
  // 时间选择
  bindTimeChange(e) {
    this.setData({
      time: e.detail.value
    });
  },
  
  // 健康状况选择
  bindHealthStatusChange(e) {
    this.setData({
      healthStatusIndex: parseInt(e.detail.value)
    });
  },
  
  // 性别选择
  radioGenderChange(e) {
    this.setData({
      gender: e.detail.value
    });
  },
  
  // 输入框事件处理
  inputName(e) {
    this.setData({ name: e.detail.value });
  },
  
  inputPhone(e) {
    this.setData({ phone: e.detail.value });
  },
  
  inputAddress(e) {
    this.setData({ address: e.detail.value });
  },
  
  inputElderName(e) {
    this.setData({ elderName: e.detail.value });
  },
  
  inputElderAge(e) {
    this.setData({ elderAge: e.detail.value });
  },
  
  inputRemark(e) {
    this.setData({
      remark: e.detail.value,
      remarkLength: e.detail.value.length
    });
  },
  
  // 表单验证
  validateForm() {
    const { 
      serviceTypeIndex, institutionIndex, date, time,
      name, phone, address, elderName, elderAge, healthStatusIndex
    } = this.data;
    
    // 验证服务类型
    if (serviceTypeIndex === -1) {
      this.showValidationError('请选择服务类型');
      return false;
    }
    
    // 验证服务机构
    if (institutionIndex === -1) {
      this.showValidationError('请选择服务机构');
      return false;
    }
    
    // 验证预约日期
    if (!date) {
      this.showValidationError('请选择预约日期');
      return false;
    }
    
    // 验证日期是否为未来日期
    const selectedDate = new Date(date);
    const today = new Date();
    today.setHours(0, 0, 0, 0);
    if (selectedDate < today) {
      this.showValidationError('预约日期不能早于今天');
      return false;
    }
    
    // 验证预约时间
    if (!time) {
      this.showValidationError('请选择预约时间');
      return false;
    }
    
    // 验证是否在营业时间内
    const selectedTime = parseInt(time.replace(':', ''));
    if (selectedTime < 800 || selectedTime > 1800) {
      this.showValidationError('预约时间应在8:00-18:00之间');
      return false;
    }
    
    // 验证申请人姓名
    if (!name.trim()) {
      this.showValidationError('请输入申请人姓名');
      return false;
    }
    
    // 姓名长度验证
    if (name.trim().length < 2 || name.trim().length > 20) {
      this.showValidationError('申请人姓名长度应在2-20个字符之间');
      return false;
    }
    
    // 验证联系电话
    if (!phone.trim()) {
      this.showValidationError('请输入联系电话');
      return false;
    }
    
    // 手机号验证
    const phoneReg = /^1[3-9]\d{9}$/;
    if (!phoneReg.test(phone.trim())) {
      this.showValidationError('请输入正确的手机号码');
      return false;
    }
    
    // 验证家庭住址
    if (!address.trim()) {
      this.showValidationError('请输入家庭住址');
      return false;
    }
    
    // 家庭住址长度验证
    if (address.trim().length < 5 || address.trim().length > 200) {
      this.showValidationError('请输入详细的家庭住址（5-200个字符）');
      return false;
    }
    
    // 验证老人姓名
    if (!elderName.trim()) {
      this.showValidationError('请输入老人姓名');
      return false;
    }
    
    // 老人姓名长度验证
    if (elderName.trim().length < 2 || elderName.trim().length > 20) {
      this.showValidationError('老人姓名长度应在2-20个字符之间');
      return false;
    }
    
    // 验证老人年龄
    if (!elderAge.trim()) {
      this.showValidationError('请输入老人年龄');
      return false;
    }
    
    // 年龄验证
    const ageNum = parseInt(elderAge.trim());
    if (isNaN(ageNum) || ageNum < 60 || ageNum > 120) {
      this.showValidationError('老人年龄应在60-120岁之间');
      return false;
    }
    
    // 验证健康状况
    if (healthStatusIndex === -1) {
      this.showValidationError('请选择老人健康状况');
      return false;
    }
    
    // 验证备注长度
    if (this.data.remark && this.data.remark.length > 200) {
      this.showValidationError('备注信息不能超过200个字符');
      return false;
    }
    
    return true;
  },

  // 显示验证错误信息
  showValidationError(message) {
    wx.showToast({ 
      title: message, 
      icon: 'none',
      duration: 2000
    });
  },
  
  // 提交预约
  submitAppointment() {
    if (!this.validateForm()) {
      return;
    }
    
    const {
      serviceTypes, serviceTypeIndex,
      institutions, institutionIndex,
      date, time, name, phone, address,
      elderName, elderAge, gender, healthStatus, healthStatusIndex,
      remark
    } = this.data;
    
    // 构建预约数据
    const appointmentData = {
      appointmentNo: this.generateAppointmentNo(),
      serviceType: serviceTypes[serviceTypeIndex],
      institution: institutions[institutionIndex],
      appointmentDate: date,
      appointmentTime: time,
      applicant: {
        name,
        phone,
        address
      },
      elder: {
        name: elderName,
        age: elderAge,
        gender,
        healthStatus: healthStatus[healthStatusIndex]
      },
      remark,
      status: 'PENDING',
      createTime: new Date().getTime()
    };
    
    // 显示加载提示
    wx.showLoading({
      title: '提交中...',
      mask: true
    });
    
    // 调用后端API提交预约
    this.submitAppointmentToServer(appointmentData);
  },

  // 生成预约编号
  generateAppointmentNo() {
    const now = new Date();
    const year = now.getFullYear();
    const month = (now.getMonth() + 1).toString().padStart(2, '0');
    const day = now.getDate().toString().padStart(2, '0');
    const hours = now.getHours().toString().padStart(2, '0');
    const minutes = now.getMinutes().toString().padStart(2, '0');
    const seconds = now.getSeconds().toString().padStart(2, '0');
    const random = Math.floor(Math.random() * 1000).toString().padStart(3, '0');
    
    return `YL${year}${month}${day}${hours}${minutes}${seconds}${random}`;
  },

  // 发送预约通知
  sendAppointmentNotification(appointmentData) {
    // 模拟发送通知给机构
    console.log('发送预约通知给机构:', appointmentData.institution.name);
    
    // 可以在这里调用实际的通知API
    // 例如：发送短信、邮件或推送通知
  },

  // 提交预约到服务器
  submitAppointmentToServer(appointmentData) {
    // 构建后端API需要的请求数据
    const requestData = {
      serviceType: appointmentData.serviceType,
      institutionId: appointmentData.institution.id,
      institutionName: appointmentData.institution.name,
      appointmentDate: appointmentData.appointmentDate,
      appointmentTime: appointmentData.appointmentTime + ':00',
      applicantName: appointmentData.applicant.name,
      applicantPhone: appointmentData.applicant.phone,
      applicantAddress: appointmentData.applicant.address,
      elderName: appointmentData.elder.name,
      elderAge: parseInt(appointmentData.elder.age),
      elderGender: appointmentData.elder.gender.toUpperCase(),
      elderHealthStatus: appointmentData.elder.healthStatus,
      remark: appointmentData.remark || ''
    };

    console.log('提交预约数据到服务器:', requestData);

    // 从本地存储读取真实 token
    const token = wx.getStorageSync('token') || 'mock-token-for-user-1';

    // 使用统一配置的 baseURL
    const config = require('../../../../utils/config.js');

    wx.request({
      url: `${config.baseURL}/elderly/appointments`,
      method: 'POST',
      header: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      },
      data: requestData,
      success: (res) => {
        wx.hideLoading();
        console.log('预约API响应 - statusCode:', res.statusCode);
        console.log('预约API响应 - data:', res.data);

        if (res.statusCode === 200) {
          if (res.data && res.data.success) {
            // API调用成功，同时保存到本地存储作为缓存
            this.saveAppointmentToLocal({
              ...appointmentData,
              id: res.data.data.id,
              appointmentNo: res.data.data.appointmentNo
            });

            // 发送预约通知
            this.sendAppointmentNotification(appointmentData);

            // 显示成功提示
            this.showSuccessModal();
          } else {
            // API返回错误
            const errorMessage = res.data.message || res.data.error || '预约失败，请重试';
            wx.showToast({
              title: errorMessage,
              icon: 'none',
              duration: 3000
            });
            console.error('预约API错误:', res.data);
          }
        } else {
          // HTTP状态码不是200
          const errorMessage = res.data?.message || res.data?.error || `服务器错误 (${res.statusCode})`;
          wx.showToast({
            title: errorMessage,
            icon: 'none',
            duration: 3000
          });
          console.error('预约API HTTP错误:', res.statusCode, res.data);
        }
      },
      fail: (error) => {
      wx.hideLoading();
        console.error('预约API调用失败:', error);
        
        // 网络错误时，先保存到本地存储
        wx.showModal({
          title: '网络异常',
          content: '无法连接服务器，预约信息已保存到本地，将在网络恢复后自动同步。',
          showCancel: false,
          success: () => {
            this.saveAppointmentToLocal(appointmentData);
            this.showSuccessModal();
          }
        });
      }
    });
  },

  // 保存预约到本地存储
  saveAppointmentToLocal(appointmentData) {
      try {
        // 获取已有预约
        let appointments = wx.getStorageSync('elderlyAppointments') || [];
        
      // 添加新预约（如果没有ID则生成一个）
      if (!appointmentData.id) {
        appointmentData.id = Date.now().toString();
      }
      
        appointments.push(appointmentData);
        
        // 保存回本地
        wx.setStorageSync('elderlyAppointments', appointments);
      console.log('预约数据已保存到本地存储');
    } catch (e) {
      console.error('保存预约到本地存储失败', e);
    }
  },
        
  // 显示成功模态框
  showSuccessModal() {
    wx.showModal({
          title: '预约成功',
      content: '您的预约申请已提交成功，我们会尽快与您联系确认。是否查看预约记录？',
      confirmText: '查看记录',
      cancelText: '返回',
      success: (modalRes) => {
        if (modalRes.confirm) {
          // 跳转到预约记录页面
          wx.showLoading({
            title: '正在跳转...',
            mask: true
          });
          
          setTimeout(() => {
            wx.hideLoading();
            wx.redirectTo({
              url: '../appointment-records/appointment-records',
          success: () => {
                console.log('成功跳转到预约记录页面');
              },
              fail: (error) => {
                console.error('跳转到预约记录页面失败:', error);
                wx.showToast({
                  title: '跳转失败，请重试',
                  icon: 'none'
                });
                // 跳转失败时返回主页面
                wx.redirectTo({
                  url: '../elderly-care'
                });
              }
            });
          }, 300);
        } else {
          // 返回养老服务主页面
          wx.showLoading({
            title: '返回中...',
            mask: true
          });
          
          setTimeout(() => {
            wx.hideLoading();
            wx.redirectTo({
              url: '../elderly-care'
            });
          }, 300);
        }
      }
    });
  }
});