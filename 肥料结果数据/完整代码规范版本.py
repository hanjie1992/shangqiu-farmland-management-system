import pandas as pd
import matplotlib.pyplot as plt
import re
import numpy as np
from sklearn.cluster import KMeans
import plotly.express as px
import seaborn as sns
import warnings
warnings.filterwarnings('ignore')


df1 = pd.read_excel('data/附件1.xlsx')  # 安徽省数据
df2 = pd.read_excel('data/附件2.xlsx', sheet_name='Sheet1')
df3 = pd.read_excel('data/附件3.xlsx')  # 原料与占比
df4 = pd.read_excel('data/附件4.xlsx', sheet_name='Sheet1')  # 技术指标
df21 = pd.read_excel('result/result2_1.xlsx', sheet_name='Sheet1')  # 技术指标
df22 = pd.read_excel('result/result2_2.xlsx', sheet_name='Sheet1')  # 技术指标


# 1.1 产品通用名称规范化
def standardize_product_name(df):
    """
    标准化产品通用名称：
        1. 移除名称中的空白字符；
        2. 统一不同名称的表述方式；
        3. 打印名称的频次；
        4. 将结果保存到Excel文件中。
    """
    # 移除产品通用名称中的所有空白字符
    df['产品通用名称'] = df['产品通用名称'].str.replace(r'\s+', '', regex=True)

    # 定义名称映射字典，用于统一名称表述
    name_mapping = {
        '掺混肥料': '复混肥料',
        '稻苗床土调酸剂': '床土调酸剂',
        '有机无机复混肥料': '有机-无机复混肥料',
        '有机－无机复混肥料': '有机-无机复混肥料'
    }

    # 使用映射字典替换产品通用名称中的特定字符串
    df['产品通用名称'] = df['产品通用名称'].replace(name_mapping)

    # 打印产品通用名称的频次
    print(df['产品通用名称'].value_counts())

    # 将处理后的数据保存到Excel文件中
    df.to_excel('result/result1_1.xlsx', index=False)



# 1.2 计算总无机养分百分比
def calculate_inorganic_nutrient(df):
    """
    计算无机养分总量并添加到数据框中。

    该函数计算给定数据框中总氮、P2O5和K2O的总和，
    并将结果（四舍五入到小数点后三位）添加到数据框中的新列'总无机养分百分比'。
    之后，它打印出'总无机养分百分比'和'正式登记证号'这两列，
    最后将整个数据框保存到一个新的Excel文件中。
    """
    # 计算总无机养分百分比，并四舍五入到小数点后三位
    df['总无机养分百分比'] = (df['总氮百分比'].astype(float) +
                         df['P2O5百分比'].astype(float) +
                         df['K2O百分比'].astype(float)).round(3)

    # 打印总无机养分百分比和正式登记证号
    print(df[['总无机养分百分比','正式登记证号']])

    # 将计算结果保存到Excel文件中
    df.to_excel('result/result1_2.xlsx', index=False)



# 2.1 筛选复混肥料并分组
def analyze_mixed_fertilizer(df):
    """
    分析复混肥料的数据。
    该函数从给定的DataFrame中筛选出产品通用名称为'复混肥料'的数据进行分析，
    将其分为10个不同的组，并生成相应的分析报告和图表。
    """
    # 筛选复混肥料数据并复制
    mix = df[df['产品通用名称'] == '复混肥料'].copy()
    # 定义复混肥料含量的最小值和最大值
    mix_min, mix_max = 0.0, 0.72
    # 定义分组的数量
    num_bins = 10
    # 计算每个分组的宽度
    delta = (mix_max - mix_min) / num_bins
    # 生成分组的边界值列表
    bins = [round(i * delta, 3) for i in range(11)]
    # 生成分组标签
    labels = [str(i) for i in range(1, 11)]
    # 根据总无机养分百分比进行分组，并添加分组标签
    mix['分组标签'] = pd.cut(mix['总无机养分百分比'], bins=bins, labels=labels)
    # 打印分组标签的分布情况
    print(mix['分组标签'].value_counts())
    # 保存结果到Excel文件
    mix.to_excel('result/result2_1.xlsx', index=False)


    # 导入绘图库
    import plotly.express as px
    # 统计分组标签的分布情况
    distribution = mix['分组标签'].value_counts().sort_index()
    # 使用Plotly绘制柱状图
    fig = px.bar(distribution,
                 x=distribution.index,
                 y=distribution.values,
                 title='复混肥料分组登记数量分布',
                 labels={'x': '分组标签', 'y': '登记数量'},
                 text_auto=True
                 )
    # 更新布局设置以支持中文显示
    fig.update_layout(
        font=dict(family="SimHei"),  # 设置字体以支持中文
        xaxis=dict(tickmode='linear'),  # 确保所有分组标签都显示
        xaxis_title='分组标签',
        yaxis_title='登记数量'
    )
    # 显示图表
    fig.show()


# 2.2 筛选有机肥料并分组
def analyze_organic_fertilizer(df):
    """
    分析有机肥料的数据并生成相应的热力图和统计结果。
    """
    # 筛选有机肥料数据并复制
    organic = df[df['产品通用名称'] == '有机肥料'].copy()
    # 分组设置
    bins1 = [0.0501 + i * 0.03799 for i in range(11)]
    bins2 = [0.0 + i * 0.09 for i in range(11)]

    labels1 = [str(i) for i in range(1, 11)]
    labels2 = [str(i) for i in range(1, 11)]

    # 根据总无机养分和有机质百分比进行数据分组并标记
    # 参数说明：
    # - bins=bins1: 指定分箱的边界值列表
    # - labels=labels1: 为每个分箱区间分配对应的类别标签
    # - include_lowest=True: 确保最小值边界点也被包含在第一个分箱区间内
    organic['标签1'] = pd.cut(organic['总无机养分百分比'], bins=bins1, labels=labels1, include_lowest=True)
    organic['标签2'] = pd.cut(organic['有机质百分比'], bins=bins2, labels=labels2,include_lowest=True)
    organic['标签'] = '(' + organic['标签1'].astype(str) + ',' + organic['标签2'].astype(str) + ')'
    # 保存结果
    organic.to_excel('result/result2_2.xlsx', index=False)

    # 导入绘图库
    import plotly.express as px
    # 创建交叉表（用于热力图数据）
    cross_table = pd.crosstab(organic['标签1'], organic['标签2'])
    # 将交叉表转换为适合绘制热力图的长格式数据
    # 过程分为两个步骤：
    # 1. reset_index重置索引：将原交叉表的索引转换为普通列，便于后续处理
    # 2. melt熔化数据：将宽格式数据转换为长格式，其中：
    #    - id_vars 指定保留作为标识的列（此处使用原交叉表的索引名）
    #    - 其他列将被转换为variable-value对的形式
    heatmap_data = cross_table.reset_index().melt(id_vars=cross_table.index.name)

    # 使用 Plotly 绘制热力图
    """
    使用Plotly Express创建热力图可视化数据分布
    该代码调用px.imshow()函数生成热力图，展示两个分类维度下的数值分布情况
    参数说明:
        - 第一个参数: 通过pivot()将DataFrame转换为矩阵格式
            * index='标签1': 指定行索引为第一个分类维度
            * columns='标签2': 指定列索引为第二个分类维度
            * values='value': 指定填充热力图的数值列
        - labels: 设置坐标轴和颜色条标签
            * x: x轴标签（有机质分组）
            * y: y轴标签（无机养分分组）
            * color: 颜色条标签（产品登记数量）
        - title: 设置图表标题
        - color_continuous_scale: 指定连续颜色标尺为'YlGnBu'(黄-绿-蓝渐变)
        - text_auto: 启用单元格内自动数值标注
    
    返回值:
        fig: 包含热力图配置的Plotly Figure对象
    """
    fig = px.imshow(
        heatmap_data.pivot(index='标签1', columns='标签2', values='value'),
        labels=dict(x="有机质分组标签", y="总无机养分分组标签", color="登记数量"),
        title="有机肥料产品分布热力图",
        color_continuous_scale='YlGnBu',
        text_auto=True  # 在热力图中显示具体数值
    )

    # 更新图表布局配置：
    # 1. 设置全局字体为中文黑体(SimHei)确保中文显示
    # 2. 配置X/Y坐标轴标题文本
    # 3. 将主标题水平居中显示
    fig.update_layout(
        font=dict(family="SimHei"),  # 设置中文字体
        xaxis_title="有机质分组标签",
        yaxis_title="总无机养分分组标签",
        title_x=0.5,  # 标题居中
    )

    # 显示图表
    fig.show()
    # 可选：保存为 HTML 文件以便后续查看或嵌入网页
    fig.write_html("result/organic_fertilizer_distribution_heatmap_plotly.html")

    # 计算各分组的登记数量
    group_counts = organic.groupby('标签').size().reset_index(name='登记数量')
    # 按登记数量排序并取前3
    top_3_groups = group_counts.sort_values(by='登记数量', ascending=False).head(3)
    print("最前3个分组及相应的产品登记数量:")
    print(top_3_groups)


# 2.3 复混肥料聚类分析
def cluster_analysis(mix_df):
    # 选择用于聚类分析的列，并将它们的数据类型转换为浮点数
    X = mix_df[['总氮百分比', 'P2O5百分比', 'K2O百分比']].astype(float)
    # 创建并训练KMeans聚类模型，超参数
    kmeans = KMeans(n_clusters=4, random_state=0).fit(X)
    # 将聚类标签添加到原始数据框中
    mix_df['聚类标签'] = kmeans.labels_

    # 获取聚类中心点
    centers = kmeans.cluster_centers_
    # 将中心点数据转换为数据框，并指定索引为分组名称
    center_df = pd.DataFrame(centers, columns=['总氮百分比', 'P2O5百分比', 'K2O百分比'],index=['分组1', '分组2', '分组3', '分组4'])
    # 打印中心点数据框
    print(center_df)
    # 保存结果到Excel文件，不包含索引
    mix_df.to_excel('result/result2_3.xlsx', index=False)

    # 创建三维散点图
    fig = px.scatter_3d(mix_df, x='总氮百分比', y='P2O5百分比', z='K2O百分比',
                        color='聚类标签', title='肥料产品的三维散点图',
                        color_continuous_scale='Viridis')
    # 显示图形
    fig.show()
    # 将三维散点图保存为HTML文件
    fig.write_html('result/mixed_fertilizer_3d_scatter.html')

    # 以下代码块被注释掉，可能是由于需要特定的pandas版本或其他原因
    # 创建矩阵图
    # fig = px.scatter_matrix(mix_df,
    #                         dimensions=['总氮百分比', 'P2O5百分比', 'K2O百分比'],
    #                         color='聚类标签', title='肥料产品的矩阵图',
    #                         color_continuous_scale='Viridis')
    # 更新布局
    # fig.update_traces(diagonal_visible=False)
    # 显示图形
    # fig.show()
    # 保存矩阵图为HTML文件
    # fig.write_html('result/mixed_fertilizer_matrix_scatter.html')

    # 绘制配对图
    g = sns.pairplot(data=mix_df,
                     vars=['总氮百分比', 'P2O5百分比', 'K2O百分比'],
                     hue='聚类标签',
                     palette='viridis',
                     height=1.5)

    # 设置配对图的标题，并调整布局
    g.fig.suptitle('肥料产品的矩阵图', y=1.02)
    plt.tight_layout()
    # 设置字体为SimHei以支持中文显示
    plt.rcParams['font.sans-serif'] = ' SimHei'
    # 保存配对图为PNG文件
    plt.savefig('result/mixed_fertilizer_matrix_scatter.png')
    # 显示配对图
    plt.show()

    # 使用Plotly库创建雷达图
    import plotly.graph_objects as go
    # 计算每个聚类的平均值
    centers = mix_df.groupby('聚类标签')[['总氮百分比', 'P2O5百分比', 'K2O百分比']].mean()
    # 标准化处理
    centers_scaled = (centers - centers.min()) / (centers.max() - centers.min())
    # 准备数据
    categories = list(centers.columns)
    fig = go.Figure()
    # 添加每个聚类的数据到雷达图
    for i in range(len(centers_scaled)):
        fig.add_trace(go.Scatterpolar(
            r=centers_scaled.iloc[i].values,
            theta=categories,
            fill='toself',
            name=f'分组{i + 1}'
        ))
    # 更新雷达图的布局
    fig.update_layout(
        polar=dict(
            radialaxis=dict(
                visible=True,
                range=[0, 1]
            )),
        showlegend=True,
        title='聚类特征雷达图'
    )
    # 显示雷达图
    fig.show()
    # 保存雷达图为HTML文件
    fig.write_html('result/mixed_fertilizer_radar_chart.html')


# 3.1 复混肥料产品登记数量变化趋势
def analyze_registration_trends(df):
    """
    分析复混肥料产品登记数量变化趋势
    """
    # 提取发证年份，第一种方式提取数据对不上
    # df['发证年份'] = pd.to_datetime(df['发证日期'], errors='coerce').dt.year
    df['发证年份'] = df['发证日期'].astype(str).str[:4]
    # 按年份和分组标签统计登记数量
    trend_result = df.groupby(['发证年份', '分组标签']).size().unstack(fill_value=0)
    # 保存结果
    print(trend_result)

    # 重置索引以便后续绘图
    trend_result = trend_result.reset_index()
    # 转换为长格式用于绘图
    trend_long = trend_result.melt(id_vars='发证年份',
                                   var_name='分组标签',
                                   value_name='登记数量')

    # 使用 Plotly 绘制折线图
    fig = px.line(trend_long,
                  x='发证年份',
                  y='登记数量',
                  color='分组标签',
                  markers=True,
                  title='复混肥料各分组登记数量随年份变化趋势')

    fig.update_layout(
        xaxis_title='发证年份',
        yaxis_title='登记数量',
        legend_title='分组标签'
    )
    # 显示图表
    fig.show()




# 3.2 有效有机肥料产品分析
def analyze_valid_organic(df):
    """
    分析有效期内的有机产品，并按省份和标签进行统计。

    该函数首先筛选出2021年9月30日仍有效的有机产品，然后根据登记证号提取省份信息，
    最后统计并输出广西壮族自治区和湖北省的前5大标签及其登记数量。
    """
    # 筛选2021年9月30日仍有效的产品
    df['有效期'] = pd.to_datetime(df['有效期'], errors='coerce')
    valid_df = df[df['有效期'] >= '2021-10-01']

    # 将筛选结果保存到Excel文件
    valid_df.to_excel("result/result3_2.xlsx", index=False)

    def extract_province(registration_number):
        """
        根据登记证号提取省份信息。
        """
        if pd.isna(registration_number):
            return '未知'
        if '桂' in registration_number:
            return '广西壮族自治区'
        elif '鄂' in registration_number:
            return '湖北省'
        else:
            return '其他'

    # 添加'省'列，应用extract_province函数提取省份信息
    valid_df['省'] = valid_df['正式登记证号'].apply(extract_province)

    # 按省份和标签分组，统计每个组的登记数量
    grouped = valid_df.groupby(['省', '标签']).size().reset_index(name='登记数量')

    # 获取广西壮族自治区和湖北省的前5大标签及其登记数量
    guangxi_top5 = grouped[grouped['省'] == '广西壮族自治区'].sort_values(by='登记数量', ascending=False).head(5)
    hubei_top5 = grouped[grouped['省'] == '湖北省'].sort_values(by='登记数量', ascending=False).head(5)

    # 输出统计结果
    print("广西前5的分组标签及登记数量：")
    print(guangxi_top5)

    print("\n湖北前5的分组标签及登记数量：")
    print(hubei_top5)




# 3.3 企业相似系数

def preprocess_ingredients(df):
    """
    原料数据预处理
    """
    #  空值填充为 0（表示不含该原料）
    df.fillna(0, inplace=True)
    print( df.columns)
    #  删除异常列："16", "无", "种"
    columns_to_drop = ["16", "无", "种"]
    df.drop(columns=[col for col in columns_to_drop if col in df.columns], errors='ignore', inplace=True)

    #  合并 "尿素尿素" 到 "尿素"
    if "尿素尿素" in df.columns:
        if "尿素" in df.columns:
            df["尿素"] += df["尿素尿素"]
        else:
            df["尿素"] = df["尿素尿素"]
        df.drop(columns=["尿素尿素"], inplace=True)

    #  合并 "高龄土" 到 "高岭土"
    if "高龄土" in df.columns:
        if "高岭土" in df.columns:
            df["高岭土"] += df["高龄土"]
        else:
            df["高岭土"] = df["高龄土"]
        df.drop(columns=["高龄土"], inplace=True)
    print(len(df))
    print(len(df.columns))

def calculate_similarity_matrix(df):
    """
    计算企业间的相似度矩阵，基于产品登记数据
    :param df: 包含企业名称和产品登记信息的数据框
    """
    # 筛选产品登记数>10的企业
    company_counts = df['企业名称'].value_counts()
    top_companies = company_counts[company_counts > 10].index.tolist()

    # Step 1: 找出所有“有效原料列”（即至少有一个非空值的列）
    all_ingredients = set()

    # 遍历所有列，只保留那些有非空值的列
    for col in df.columns:
        if df[col].dtype == 'object':
            # 对于字符串类型，检查是否有非空字符串或非 NaN 值
            if df[col].notna().any() and not (df[col] == '').all():
                all_ingredients.add(col)
        else:
            # 对于数值型列，检查是否有非零或非 NaN 值
            if df[col].notna().any() and not (df[col] == 0).all():
                all_ingredients.add(col)

    print("有效原料列:", all_ingredients)

    # Step 2: 构建每个企业的原料集合
    company_ingredients = {}

    for company in top_companies:
        company_df = df[df['企业名称'] == company]
        ingredients = set()
        for col in all_ingredients:
            # 检查该企业在这列是否有非空/非零值
            values = company_df[col].dropna()
            if not values.empty:
                if values.dtype == 'object':
                    # 如果是字符串类型，检查是否有非空字符串
                    if any(value != '' for value in values):
                        ingredients.add(col)
                else:
                    # 如果是数值类型，检查是否有非零值
                    if any(value != 0 for value in values):
                        ingredients.add(col)
        company_ingredients[company] = ingredients

    print(all_ingredients)
    print(company_ingredients)

    from collections import Counter
    # 提取所有原料，并统计每个原料出现的次数
    ingredient_counts = Counter()
    for ingredients in company_ingredients.values():
        ingredient_counts.update(ingredients)
    # 打印统计结果
    print(ingredient_counts)

    import pandas as pd
    import numpy as np
    # Step 1: 构建特征矩阵
    companies = list(company_ingredients.keys())
    features = list(set().union(*company_ingredients.values()))
    matrix = pd.DataFrame(0, index=companies, columns=features)

    # 填充特征矩阵
    for company, ingredients in company_ingredients.items():
        for ing in ingredients:
            matrix.loc[company, ing] = 1

    # Step 2: 计算 Jaccard 相似度矩阵
    from sklearn.metrics import pairwise_distances
    jaccard_matrix = 1 - pairwise_distances(matrix.values, metric='jaccard')
    jaccard_df = pd.DataFrame(np.round(jaccard_matrix, 4), index=companies, columns=companies)

    print("杰卡德相似系数矩阵：")
    print(jaccard_df)
    # Step 3: 保存到 Excel 文件
    jaccard_df.to_excel("result/result3_3.xlsx")



# =====================
# 4. 肥料产品属性提取
# =====================
def extract_fertilizer_attributes(df):
    """
    提取肥料产品属性
    """
    import re
    # 如果技术指标列有缺失，用空字符串填充
    df['技术指标'] = df['技术指标'].astype(str).fillna('')  # 先转换类型再填充空值
    # 初始化各列
    df['总养分百分比'] = ''  # 用于保存总养分的百分比
    df['有机质百分比'] = ''  # 用于保存有机质的百分比
    df['氮百分比'] = ''  # 用于保存氮的百分比
    df['磷百分比'] = ''  # 用于保存磷的百分比
    df['钾百分比'] = ''  # 用于保存钾的百分比
    df['含氯情况'] = ''  # 用于保存含氯情况

    # 步骤1：技术指标的数据预处理与提取
    for idx, row in df.iterrows():
        tech_indicator = str(row['技术指标'])  # 强制转换为字符串
        # 如果技术指标列有缺失，用空字符串填充
        if pd.isna(tech_indicator):
            tech_indicator = ''

        # Step1: 规范化
        # 全角转半角，去除多余字符
        tech_indicator = tech_indicator.replace('（', '(') \
            .replace('）', ')') \
            .replace('，', ',') \
            .replace('：', ':') \
            .replace('≥', '=') \
            .replace('≧', '=') \
            .replace('％', '%') \
            .replace(' ', '') \
            .replace('、', '') \
            .replace(':', '') \
            .replace('。', '')

        # 将总养分和有机质的格式规范化：添加“总养分=”和“有机质=”
        # 但是，原始数据中可能已经存在，我们主要用正则表达式提取，所以这一步可以省略，直接通过正则表达式提取。

        # Step2: 提取总养分和有机质
        # 提取总分：正则表达式匹配“总养分[=]([\d.]+)%”，注意可能有括号等
        # 正则表达式模式：匹配'总养分='后紧跟的数字百分比值
        # 模式说明：
        #   - '总养分[=]' 匹配字面字符串"总养分=" ([=]表示等号字符)
        #   - ([\d.]+)   捕获组：匹配1个或多个数字或小数点(用于提取百分比数值)
        #   - '%'        匹配结尾的百分号字符
        # 匹配示例：
        #   - 输入"总养分=15.5%" → 捕获组返回"15.5"
        #   - 输入"总养分=20%"   → 捕获组返回"20"
        pattern_total = r'总养分[=]([\d.]+)%'
        match_total = re.search(pattern_total, tech_indicator)
        total_nutrient = match_total.group(1) if match_total else ''
        # 保存总养分百分比
        df.at[idx, '总养分百分比'] = total_nutrient + '%' if total_nutrient else '0%'

        # 提取有机质
        pattern_organic = r'有机质[=]([\d.]+)%'
        match_organic = re.search(pattern_organic, tech_indicator)
        organic = match_organic.group(1) if match_organic else ''
        # 保存有机质百分比
        df.at[idx, '有机质百分比'] = organic + '%' if organic else '0%'

        # 如果产品通用名称是复混肥料或掺混肥料，有机质百分比设为0%（根据DOC2的Step2第4点）
        if row['产品通用名称'] in ['复混肥料', '掺混肥料']:
            df.at[idx, '有机质百分比'] = '0%'

        # Step3: 提取氮磷钾配比
        # 正则表达式匹配“XX-XX-XX”格式，其中XX为数字
        pattern_ratio = r'(\d+)[—\-](\d+)[—\-](\d+)'
        match_ratio = re.search(pattern_ratio, tech_indicator)
        if match_ratio:
            N = match_ratio.group(1)
            P = match_ratio.group(2)
            K = match_ratio.group(3)
        else:
            # 如果没有匹配到，设置为1-1-1（注意：DOC2中写的是设置为1-1-1，但这里我们保存为三个1，然后后续计算百分比时会用总养分乘以比例）
            N, P, K = '1', '1', '1'

        # 保存到对应的列
        df.at[idx, '氮百分比'] = N + '%'
        df.at[idx, '磷百分比'] = P + '%'
        df.at[idx, '钾百分比'] = K + '%'

        # 这里我们直接使用配比中的数字作为百分比。
        # Step4: 提取含氯情况
        pattern_chlorine = r'([无低中高])氯'
        match_chlorine = re.findall(pattern_chlorine, tech_indicator)
        if match_chlorine:
            # 如果匹配到多个，取第一个属于['无','低','中','高']的？但是DOC2中写的是提取属于这四个的
            chlorine_list = [c for c in match_chlorine if c in ['无', '低', '中', '高']]
            if chlorine_list:
                chlorine = chlorine_list[0] + '氯'
            else:
                chlorine = '无氯'
        else:
            chlorine = '无氯'

        # 特殊情况：如果技术指标中没有给出含氯情况，设为无氯。但是上面已经处理了，所以直接保存。
        df.at[idx, '含氯情况'] = chlorine

    # 步骤2：原料名称及其百分比的提取
    # 创建一个新的DataFrame来存储原料数据，每行一个原料，有序号、原料名称、百分比
    ingredient_list = []

    for idx, row in df.iterrows():
        ingredients_str = row['原料与占比']
        # 如果为空，跳过
        if pd.isna(ingredients_str) or ingredients_str == '':
            continue

        # Step1: 预处理与规范化
        # 全角转半角
        ingredients_str = ingredients_str.replace('（', '(').replace('）', ')').replace('，', ',').replace('：', ':').replace(
            '≥', '>=').replace('％', '%')
        # 去除空格、括号和大于等于号（注意：DOC2要求去除括号，但我们的数据中是“原料(占XX%)”，括号是分隔符，所以去除括号，这样就没有括号了）
        ingredients_str = ingredients_str.replace(' ', '').replace('(', '').replace(')', '').replace('>=', '')

        # Step2: 以逗号分隔
        ingredients = ingredients_str.split(',')

        for ingredient in ingredients:
            # 每个字符串应该是“原料占XX%”的形式
            # 使用正则表达式分离原料和百分比
            pattern_ing = r'(.+)占([\d.]+)%'
            match_ing = re.search(pattern_ing, ingredient)
            if match_ing:
                name = match_ing.group(1).strip()
                percent = match_ing.group(2) + '%'
                # 保存到列表
                ingredient_list.append({
                    '序号': row['序号'],
                    '原料名称': name,
                    '百分比(%)': percent
                })
            else:
                # 如果无法匹配，可能是其他格式，这里我们跳过，或者记录错误
                # 根据DOC2，去除无法正确分隔的多余字符，这里我们跳过
                continue

    # 创建原料的DataFrame
    df_ingredients = pd.DataFrame(ingredient_list)

    # 保存结果到两个Excel文件
    # 第一个结果：result4_1.xlsx，包含原表格的列以及新提取的列（总养分百分比、有机质百分比、氮百分比、磷百分比、钾百分比、含氯情况）
    df_result1 = df[
        ['序号', '产品通用名称',  '氮百分比', '磷百分比', '钾百分比', '有机质百分比', '含氯情况']]
    df_result1.to_excel('result/result4_1.xlsx', index=False)

    # 第二个结果：result4_2.xlsx，包含序号、原料名称、百分比
    df_ingredients.to_excel('result/result4_2.xlsx', index=False)


extract_fertilizer_attributes(df4)

if  __name__ == '__main__':
    # 1.1 产品通用名称规范化
    standardize_product_name(df1)
    #  1.2 计算总无机养分百分比
    calculate_inorganic_nutrient(df1)
    # 2.1 筛选复混肥料并分组
    analyze_mixed_fertilizer(df2)
    # 2.2 筛选有机肥料并分组
    analyze_organic_fertilizer(df2)
    # 2.3 复混肥料聚类分析
    cluster_analysis(df2)
    #3.1 复混肥料产品登记数量变化趋势
    analyze_registration_trends(df21)
    # 3.2 有效有机肥料产品分析
    analyze_valid_organic(df22)
    # 3.3 企业相似系数
    calculate_similarity_matrix(df3)
    # 4. 肥料产品属性提取
    extract_fertilizer_attributes(df4)
    pass